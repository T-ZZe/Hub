package fr.hubcore.npc;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gere les PNJ du Hub. Ce sont de vrais mobs (sans IA, invulnerables, sans collision)
 * marques par un tag persistant. Leurs positions sont sauvegardees dans npcs.yml
 * et une tache de surveillance (1 fois par seconde) les recree/replace si besoin.
 */
public final class NpcManager {

    private final HubCore plugin;
    private final NamespacedKey npcKey;
    private final File file;
    private final Map<String, Location> locations = new LinkedHashMap<>();

    public NpcManager(HubCore plugin) {
        this.plugin = plugin;
        this.npcKey = new NamespacedKey(plugin, "npc_id");
        this.file = new File(plugin.getDataFolder(), "npcs.yml");
    }

    // ------------------------------------------------------------ cycle de vie

    public void start() {
        load();
        // Force le chargement des chunks des PNJ pour que la surveillance puisse les verifier
        for (Location loc : locations.values()) {
            loc.getWorld().getChunkAtAsync(loc);
        }
        Bukkit.getScheduler().runTaskTimer(plugin, this::guard, 40L, 20L);
    }

    private void load() {
        locations.clear();
        if (!file.exists()) return;

        ConfigurationSection root = YamlConfiguration.loadConfiguration(file).getConfigurationSection("npcs");
        if (root == null) return;

        for (String id : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(id);
            if (s == null) continue;
            World world = Bukkit.getWorld(s.getString("world", ""));
            if (world == null) {
                plugin.getLogger().warning("PNJ '" + id + "' ignore : monde introuvable.");
                continue;
            }
            locations.put(id, new Location(world,
                    s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                    (float) s.getDouble("yaw"), (float) s.getDouble("pitch")));
        }
    }

    private void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        locations.forEach((id, l) -> {
            String p = "npcs." + id + ".";
            yaml.set(p + "world", l.getWorld().getName());
            yaml.set(p + "x", l.getX());
            yaml.set(p + "y", l.getY());
            yaml.set(p + "z", l.getZ());
            yaml.set(p + "yaw", l.getYaw());
            yaml.set(p + "pitch", l.getPitch());
        });
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Impossible de sauvegarder npcs.yml : " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------ API publique

    /** Cree (ou deplace) le PNJ du mode donne a la position indiquee. */
    public void create(String id, Location raw) {
        Location loc = new Location(raw.getWorld(), raw.getBlockX() + 0.5, raw.getY(), raw.getBlockZ() + 0.5,
                raw.getYaw(), 0f);
        removeEntities(id, loc.getWorld());
        locations.put(id, loc);
        save();
        spawn(id, loc);
    }

    /** Supprime le PNJ. Retourne false s'il n'existait pas. */
    public boolean remove(String id) {
        Location loc = locations.remove(id);
        if (loc == null) return false;
        loc.getChunk(); // s'assure que le chunk est charge
        removeEntities(id, loc.getWorld());
        save();
        return true;
    }

    /** Recree tous les PNJ (apres /hub reload, pour appliquer noms et apparences). */
    public void respawnAll() {
        for (Map.Entry<String, Location> entry : locations.entrySet()) {
            Location loc = entry.getValue();
            loc.getChunk();
            removeEntities(entry.getKey(), loc.getWorld());
            spawn(entry.getKey(), loc);
        }
    }

    /** Retourne l'identifiant du mode si l'entite est un PNJ du Hub, sinon null. */
    public String idOf(Entity entity) {
        return entity.getPersistentDataContainer().get(npcKey, PersistentDataType.STRING);
    }

    public boolean isNpc(Entity entity) {
        return idOf(entity) != null;
    }

    // ------------------------------------------------------------ interne

    private void guard() {
        for (String id : locations.keySet().toArray(new String[0])) {
            ensure(id);
        }
    }

    /** Verifie que le PNJ existe, est unique et bien place (uniquement si son chunk est charge). */
    private void ensure(String id) {
        Location loc = locations.get(id);
        if (loc == null) return;

        World world = loc.getWorld();
        int cx = loc.getBlockX() >> 4;
        int cz = loc.getBlockZ() >> 4;
        if (!world.isChunkLoaded(cx, cz)) return;

        Chunk chunk = world.getChunkAt(cx, cz);
        if (!chunk.isEntitiesLoaded()) return; // evite de creer des doublons pendant le chargement

        LivingEntity npc = find(chunk, id);
        if (npc == null) {
            spawn(id, loc);
        } else if (npc.getLocation().distanceSquared(loc) > 0.0025) {
            npc.teleport(loc);
            npc.setVelocity(new org.bukkit.util.Vector(0, 0, 0));
        }
    }

    private LivingEntity find(Chunk chunk, String id) {
        LivingEntity found = null;
        for (Entity e : chunk.getEntities()) {
            if (e instanceof LivingEntity living && id.equals(idOf(living))) {
                if (found == null) {
                    found = living;
                } else {
                    living.remove(); // doublon
                }
            }
        }
        return found;
    }

    private void removeEntities(String id, World world) {
        for (Entity e : world.getEntities()) {
            if (id.equals(idOf(e))) {
                e.remove();
            }
        }
    }

    private void spawn(String id, Location loc) {
        String typeName = plugin.getConfig().getString("npcs." + id + ".entity", "villager");
        EntityType type = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft(typeName.toLowerCase()));
        Class<? extends Entity> entityClass = type == null ? null : type.getEntityClass();
        if (entityClass == null || !LivingEntity.class.isAssignableFrom(entityClass)) {
            plugin.getLogger().warning("Type d'entite invalide pour le PNJ '" + id + "' : " + typeName);
            return;
        }

        String name = plugin.getConfig().getString("npcs." + id + ".name", id);
        loc.getWorld().spawn(loc, entityClass, entity -> {
            LivingEntity npc = (LivingEntity) entity;
            npc.setAI(false);                    // immobile
            npc.setInvulnerable(true);           // invulnerable
            npc.setCollidable(false);            // ne peut pas etre pousse
            npc.setGravity(false);
            npc.setSilent(true);
            npc.setPersistent(true);
            npc.setRemoveWhenFarAway(false);
            npc.setCanPickupItems(false);
            npc.customName(Messages.parse(name));
            npc.setCustomNameVisible(true);
            npc.getPersistentDataContainer().set(npcKey, PersistentDataType.STRING, id);
        });
    }
}
