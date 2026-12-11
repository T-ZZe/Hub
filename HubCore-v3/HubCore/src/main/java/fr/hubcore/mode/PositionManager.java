package fr.hubcore.mode;

import fr.hubcore.HubCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/** Memorise la derniere position de chaque joueur dans un mode (positions.yml). */
public final class PositionManager {

    private final HubCore plugin;
    private final File file;
    private final YamlConfiguration yaml;

    public PositionManager(HubCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "positions.yml");
        this.yaml = YamlConfiguration.loadConfiguration(file);
    }

    public void save(String modeId, UUID player, Location loc) {
        String p = modeId + "." + player + ".";
        yaml.set(p + "world", loc.getWorld().getName());
        yaml.set(p + "x", loc.getX());
        yaml.set(p + "y", loc.getY());
        yaml.set(p + "z", loc.getZ());
        yaml.set(p + "yaw", loc.getYaw());
        yaml.set(p + "pitch", loc.getPitch());
        flush();
    }

    /** Derniere position connue, ou null (jamais venu / monde introuvable / position effacee). */
    public Location get(String modeId, UUID player) {
        ConfigurationSection s = yaml.getConfigurationSection(modeId + "." + player);
        if (s == null) return null;
        World world = Bukkit.getWorld(s.getString("world", ""));
        if (world == null) return null;
        return new Location(world, s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
    }

    /** A utiliser quand la position n'a plus de sens (ex: mort en Hardcore). */
    public void clear(String modeId, UUID player) {
        yaml.set(modeId + "." + player, null);
        flush();
    }

    private void flush() {
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Impossible de sauvegarder positions.yml : " + ex.getMessage());
        }
    }
}
