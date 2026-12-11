package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.mode.ServerMode;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

/** Memorise la position d'un joueur quand il quitte un mode (ex: Hardcore -> Hub). */
public final class PositionListener implements Listener {

    private final HubCore plugin;

    public PositionListener(HubCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getWorld() == null || to.getWorld() == null) return;

        ServerMode mode = plugin.modeManager().byWorld(from.getWorld());
        if (mode == null || !mode.restorePosition()) return;
        if (mode.ownsWorld(to.getWorld())) return; // deplacement interne (Nether, End...)

        plugin.positions().save(mode.id(), event.getPlayer().getUniqueId(), from);
    }
}
