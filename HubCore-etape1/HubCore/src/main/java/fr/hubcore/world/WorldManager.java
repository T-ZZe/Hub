package fr.hubcore.world;

import fr.hubcore.HubCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashSet;
import java.util.Set;

/** Creation et chargement des mondes (Hub vide, modes vides ou normaux). */
public final class WorldManager {

    private final HubCore plugin;
    private final Set<String> voidWorlds = new HashSet<>();

    public WorldManager(HubCore plugin) {
        this.plugin = plugin;
    }

    public String hubWorldName() {
        return plugin.getConfig().getString("hub.world", "hub");
    }

    public World loadHub() {
        return getOrCreate(hubWorldName(), true);
    }

    public World hubWorld() {
        return Bukkit.getWorld(hubWorldName());
    }

    public Location hubSpawn() {
        World world = hubWorld();
        return world == null ? null : world.getSpawnLocation().add(0.5, 0, 0.5);
    }

    /** Charge le monde s'il existe, le cree sinon. */
    public World getOrCreate(String name, boolean voidWorld) {
        if (voidWorld) {
            voidWorlds.add(name);
        }
        World existing = Bukkit.getWorld(name);
        if (existing != null) {
            return existing;
        }

        WorldCreator creator = new WorldCreator(name);
        if (voidWorld) {
            creator.generator(new VoidChunkGenerator(spawnY()));
            creator.generateStructures(false);
        }

        World world = creator.createWorld();
        if (world == null) {
            plugin.getLogger().severe("Impossible de creer le monde : " + name);
            return null;
        }

        if (voidWorld) {
            world.setSpawnLocation(0, spawnY(), 0);
            buildPlatform(world);
        }
        plugin.getLogger().info("Monde charge : " + name + (voidWorld ? " (vide)" : ""));
        return world;
    }

    private int spawnY() {
        return plugin.getConfig().getInt("void-worlds.platform.y", 64) + 1;
    }

    /** Petite plateforme de depart, posee une seule fois (si le bloc central est vide). */
    private void buildPlatform(World world) {
        ConfigurationSection cfg = plugin.getConfig().getConfigurationSection("void-worlds.platform");
        if (cfg == null || !cfg.getBoolean("enabled", true)) {
            return;
        }
        Material material = Material.matchMaterial(cfg.getString("material", "SMOOTH_STONE"));
        if (material == null || !material.isBlock()) {
            material = Material.SMOOTH_STONE;
        }
        int radius = Math.max(1, cfg.getInt("radius", 10));
        int y = cfg.getInt("y", 64);

        if (!world.getBlockAt(0, y, 0).getType().isAir()) {
            return;
        }
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    world.getBlockAt(x, y, z).setType(material, false);
                }
            }
        }
    }

    /** Tache legere (toutes les 5 s) : fige le jour et supprime la pluie dans les mondes vides. */
    public void startMaintenance() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfig().getBoolean("void-worlds.lock-day", true)) {
                return;
            }
            for (String name : voidWorlds) {
                World world = Bukkit.getWorld(name);
                if (world == null) continue;
                world.setTime(6000L);
                if (world.hasStorm()) {
                    world.setStorm(false);
                }
            }
        }, 100L, 100L);
    }
}
