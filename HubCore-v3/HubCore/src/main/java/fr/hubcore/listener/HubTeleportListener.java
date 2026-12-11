package fr.hubcore.listener;

import fr.hubcore.HubCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Annule le compte a rebours du /hub si le joueur bouge ou subit des degats. */
public final class HubTeleportListener implements Listener {

    private final HubCore plugin;

    public HubTeleportListener(HubCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) return;
        plugin.hubTeleporter().abort(event.getPlayer(), "teleport-cancelled-move");
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            plugin.hubTeleporter().abort(player, "teleport-cancelled-damage");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.hubTeleporter().abortSilently(event.getPlayer().getUniqueId());
    }
}
