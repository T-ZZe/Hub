package fr.hubcore.combat;

import fr.hubcore.HubCore;
import fr.hubcore.mode.ServerMode;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Etat de combat des joueurs (base de l'etape 3).
 * Pour l'instant : duree + modes concernes via config.yml. La GUI /combat arrive plus tard.
 */
public final class CombatManager {

    private final HubCore plugin;
    private final Map<UUID, Long> expiry = new HashMap<>();

    public CombatManager(HubCore plugin) {
        this.plugin = plugin;
    }

    public boolean enabled() {
        return plugin.getConfig().getBoolean("combat.enabled", true);
    }

    /** Le combat est-il actif dans ce monde ? (selon combat.modes) */
    public boolean appliesIn(World world) {
        ServerMode mode = plugin.modeManager().byWorld(world);
        return mode != null && plugin.getConfig().getStringList("combat.modes").contains(mode.id());
    }

    public void tag(Player player) {
        long duration = plugin.getConfig().getInt("combat.duration-seconds", 30) * 1000L;
        expiry.put(player.getUniqueId(), System.currentTimeMillis() + duration);
    }

    public boolean isInCombat(Player player) {
        if (!enabled()) return false;
        Long end = expiry.get(player.getUniqueId());
        if (end == null) return false;
        if (System.currentTimeMillis() >= end) {
            expiry.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    public int remainingSeconds(Player player) {
        Long end = expiry.get(player.getUniqueId());
        if (end == null) return 0;
        return (int) Math.max(0, Math.ceil((end - System.currentTimeMillis()) / 1000.0));
    }

    public void clear(UUID player) {
        expiry.remove(player);
    }
}
