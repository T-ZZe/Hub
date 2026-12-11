package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.mode.HardcoreMode;
import fr.hubcore.mode.ServerMode;
import fr.hubcore.util.Messages;
import fr.hubcore.util.TimeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Regles Hardcore : bannissement a la mort (uniquement dans les mondes du Hardcore),
 * respawn au Hub, interdiction d'entrer pour un joueur banni.
 */
public final class HardcoreListener implements Listener {

    private final HubCore plugin;
    private final Set<UUID> sentToHub = new HashSet<>();

    public HardcoreListener(HubCore plugin) {
        this.plugin = plugin;
    }

    private boolean serverScope() {
        return plugin.getConfig().getString("hardcore.ban-scope", "MODE").equalsIgnoreCase("SERVER");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        HardcoreMode hardcore = plugin.modeManager().hardcore();
        if (hardcore == null || !hardcore.ownsWorld(player.getWorld())) return; // Hardcore uniquement
        if (player.hasPermission("hubcore.hardcore.bypass")) return;

        int hours = plugin.settings().banHours();
        plugin.bans().ban(player.getUniqueId(), player.getName(), hours);
        plugin.positions().clear(hardcore.id(), player.getUniqueId());
        sentToHub.add(player.getUniqueId());

        if (serverScope()) {
            Component kick = Messages.raw("hardcore-kick", Placeholder.unparsed("time", TimeUtil.formatHours(hours)));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) player.kick(kick);
            }, 2L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        boolean banned = sentToHub.remove(player.getUniqueId());

        // player.getWorld() est encore le monde de la mort
        ServerMode mode = plugin.modeManager().byWorld(player.getWorld());
        Location target = (!banned && mode != null) ? mode.spawn() : plugin.worldManager().hubSpawn();
        if (target != null) {
            event.setRespawnLocation(target);
        }

        if (banned) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    Messages.send(player, "hardcore-death", Placeholder.unparsed("time",
                            TimeUtil.formatMillis(plugin.bans().remainingMillis(player.getUniqueId()))));
                }
            }, 10L);
        }
    }

    /** Securite : un joueur banni qui arrive dans le Hardcore (connexion, /tp...) est renvoye au Hub. */
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        expelIfBanned(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        expelIfBanned(event.getPlayer());
    }

    private void expelIfBanned(Player player) {
        HardcoreMode hardcore = plugin.modeManager().hardcore();
        if (hardcore == null || !hardcore.ownsWorld(player.getWorld())) return;
        if (!plugin.bans().isBanned(player.getUniqueId()) || player.hasPermission("hubcore.hardcore.bypass")) return;

        Location hub = plugin.worldManager().hubSpawn();
        if (hub != null) {
            player.teleportAsync(hub);
            Messages.send(player, "hardcore-banned", Placeholder.unparsed("time",
                    TimeUtil.formatMillis(plugin.bans().remainingMillis(player.getUniqueId()))));
        }
    }

    /** Bannissement "SERVER" : refuse la connexion pendant la duree du ban. */
    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!serverScope() || !plugin.bans().isBanned(event.getUniqueId())) return;
        event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, Messages.raw("hardcore-kick",
                Placeholder.unparsed("time", TimeUtil.formatMillis(plugin.bans().remainingMillis(event.getUniqueId())))));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        sentToHub.remove(event.getPlayer().getUniqueId());
    }
}
