package fr.hubcore.mode;

import fr.hubcore.HubCore;
import org.bukkit.World;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Registre de tous les modes de jeu. */
public final class ModeManager {

    private final Map<String, ServerMode> modes = new LinkedHashMap<>();

    public ModeManager(HubCore plugin) {
        register(new HardcoreMode(plugin));
        register(new FfaMode(plugin));
        register(new EventMode(plugin));
    }

    private void register(ServerMode mode) {
        modes.put(mode.id(), mode);
    }

    public void loadWorlds() {
        modes.values().forEach(ServerMode::load);
    }

    public ServerMode get(String id) {
        return id == null ? null : modes.get(id.toLowerCase());
    }

    public HardcoreMode hardcore() {
        return modes.get("hardcore") instanceof HardcoreMode hc ? hc : null;
    }

    public Collection<String> ids() {
        return modes.keySet();
    }

    /** Retrouve le mode associe a un monde (null si aucun). */
    public ServerMode byWorld(World world) {
        for (ServerMode mode : modes.values()) {
            if (mode.ownsWorld(world)) {
                return mode;
            }
        }
        return null;
    }
}
