package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.mode.ServerMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Envoie les joueurs au Hub a la connexion (sauf modes qui conservent la position). */
public final class JoinListener implements Listener {

    private final HubCore plugin;

    public JoinListener(HubCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("hub.teleport-on-join", true)) return;

        Player player = event.getPlayer();
        ServerMode current = plugin.modeManager().byWorld(player.getWorld());
        if (current != null && current.keepPositionOnRejoin()) return;

        Location spawn = plugin.worldManager().hubSpawn();
        if (spawn != null) {
            player.teleportAsync(spawn);
        }
    }
}
