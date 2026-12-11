package fr.hubcore.hardcore;

import fr.hubcore.HubCore;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Bannissements Hardcore (bans.yml). Thread-safe en lecture (verification a la connexion). */
public final class BanManager {

    private final HubCore plugin;
    private final File file;
    private final Map<UUID, Long> expiries = new ConcurrentHashMap<>();
    private final Map<UUID, String> names = new ConcurrentHashMap<>();

    public BanManager(HubCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "bans.yml");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        ConfigurationSection root = YamlConfiguration.loadConfiguration(file).getConfigurationSection("bans");
        if (root == null) return;
        for (String key : root.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                long expires = root.getLong(key + ".expires");
                if (expires > System.currentTimeMillis()) {
                    expiries.put(uuid, expires);
                    names.put(uuid, root.getString(key + ".name", key));
                }
            } catch (IllegalArgumentException ignored) {
                // cle invalide : ignoree
            }
        }
    }

    public boolean isBanned(UUID uuid) {
        Long end = expiries.get(uuid);
        return end != null && System.currentTimeMillis() < end;
    }

    public long remainingMillis(UUID uuid) {
        Long end = expiries.get(uuid);
        return end == null ? 0 : Math.max(0, end - System.currentTimeMillis());
    }

    public void ban(UUID uuid, String name, int hours) {
        expiries.put(uuid, System.currentTimeMillis() + hours * 3_600_000L);
        names.put(uuid, name);
        save();
    }

    /** Debannit par pseudo (insensible a la casse). Retourne false si personne ne correspond. */
    public boolean unbanByName(String name) {
        for (Map.Entry<UUID, String> entry : names.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(name) && isBanned(entry.getKey())) {
                expiries.remove(entry.getKey());
                names.remove(entry.getKey());
                save();
                return true;
            }
        }
        return false;
    }

    public Collection<String> bannedNames() {
        List<String> result = new ArrayList<>();
        for (Map.Entry<UUID, String> entry : names.entrySet()) {
            if (isBanned(entry.getKey())) result.add(entry.getValue());
        }
        return result;
    }

    private void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        long now = System.currentTimeMillis();
        expiries.forEach((uuid, end) -> {
            if (end > now) {
                yaml.set("bans." + uuid + ".name", names.getOrDefault(uuid, uuid.toString()));
                yaml.set("bans." + uuid + ".expires", end);
            }
        });
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Impossible de sauvegarder bans.yml : " + ex.getMessage());
        }
    }
}
