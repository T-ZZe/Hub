package fr.hubcore.mode;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.UUID;

import fr.hubcore.util.TimeUtil;

/**
 * Mode Hardcore : monde normal + dimensions dediees (hardcore_nether, hardcore_the_end).
 * Toute la logique Hardcore (ban, portails, combat...) ne s'applique que dans ces mondes.
 */
public final class HardcoreMode extends BaseMode {

    public HardcoreMode(HubCore plugin) {
        super(plugin, "hardcore");
    }

    @Override
    public void load() {
        super.load();
        World overworld = world();
        if (overworld == null) return;
        createDimension(worldName() + "_nether", World.Environment.NETHER, overworld);
        createDimension(worldName() + "_the_end", World.Environment.THE_END, overworld);
    }

    private void createDimension(String name, World.Environment environment, World overworld) {
        if (Bukkit.getWorld(name) != null) return;
        World created = new WorldCreator(name).environment(environment).seed(overworld.getSeed()).createWorld();
        if (created == null) {
            plugin.getLogger().severe("Impossible de creer la dimension : " + name);
        } else {
            plugin.getLogger().info("Dimension chargee : " + name);
        }
    }

    public World netherWorld() {
        return Bukkit.getWorld(worldName() + "_nether");
    }

    public World endWorld() {
        return Bukkit.getWorld(worldName() + "_the_end");
    }

    @Override
    public boolean keepPositionOnRejoin() {
        return true; // un survivant qui se reconnecte reste dans son monde
    }

    @Override
    public boolean restorePosition() {
        return true; // retour du Hub = on reapparait la ou on etait
    }

    /** Un joueur banni ne peut pas entrer en Hardcore. */
    @Override
    public void teleport(Player player) {
        UUID uuid = player.getUniqueId();
        if (plugin.bans().isBanned(uuid)) {
            Messages.send(player, "hardcore-banned",
                    Placeholder.unparsed("time", TimeUtil.formatMillis(plugin.bans().remainingMillis(uuid))));
            return;
        }
        super.teleport(player);
    }

    /** Plateforme d'obsidienne de l'End (comme en vanilla), recreee si elle a disparu. */
    public void ensureEndPlatform(World end) {
        if (end.getBlockAt(100, 48, 0).getType() == Material.OBSIDIAN) return;
        for (int x = 98; x <= 102; x++) {
            for (int z = -2; z <= 2; z++) {
                end.getBlockAt(x, 48, z).setType(Material.OBSIDIAN, false);
                for (int dy = 1; dy <= 3; dy++) {
                    end.getBlockAt(x, 48 + dy, z).setType(Material.AIR, false);
                }
            }
        }
    }

    /** Ramene au spawn du Hardcore tous les joueurs d'une dimension qui vient d'etre fermee. */
    public void evacuate(World world) {
        Location spawn = spawn();
        if (world == null || spawn == null) return;
        for (Player player : world.getPlayers()) {
            player.teleportAsync(spawn);
            Messages.send(player, "dimension-closed");
        }
    }
}
