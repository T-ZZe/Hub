package fr.hubcore.teleport;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Retour au Hub : refuse en combat, compte a rebours configurable, annulable. */
public final class HubTeleporter {

    private final HubCore plugin;
    private final Map<UUID, BukkitTask> pending = new HashMap<>();

    public HubTeleporter(HubCore plugin) {
        this.plugin = plugin;
    }

    public boolean isPending(Player player) {
        return pending.containsKey(player.getUniqueId());
    }

    public void request(Player player) {
        Location spawn = plugin.worldManager().hubSpawn();
        if (spawn == null) {
            Messages.send(player, "world-unavailable");
            return;
        }
        if (player.getWorld().equals(spawn.getWorld())) {
            Messages.send(player, "already-in-hub");
            return;
        }
        if (blockedByCombat(player)) return;
        if (isPending(player)) {
            Messages.send(player, "teleport-already-pending");
            return;
        }

        int delay = plugin.getConfig().getInt("hub.teleport-delay-seconds", 5);
        if (delay <= 0 || player.hasPermission("hubcore.bypass.delay")) {
            teleportNow(player);
            return;
        }

        UUID uuid = player.getUniqueId();
        Messages.send(player, "teleport-countdown-start", Placeholder.unparsed("seconds", String.valueOf(delay)));

        BukkitTask task = new BukkitRunnable() {
            int remaining = delay;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    pending.remove(uuid);
                    cancel();
                    return;
                }
                if (plugin.combat().isInCombat(player)) {
                    abort(player, "teleport-cancelled-combat");
                    return;
                }
                if (remaining <= 0) {
                    pending.remove(uuid);
                    cancel();
                    teleportNow(player);
                    return;
                }
                player.sendActionBar(Messages.raw("countdown-actionbar",
                        Placeholder.unparsed("seconds", String.valueOf(remaining))));
                remaining--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        pending.put(uuid, task);
    }

    /** Annule le compte a rebours (si en cours) et previent le joueur. */
    public void abort(Player player, String messageKey) {
        if (pending.isEmpty()) return;
        BukkitTask task = pending.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            Messages.send(player, messageKey);
        }
    }

    public void abortSilently(UUID uuid) {
        BukkitTask task = pending.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    private boolean blockedByCombat(Player player) {
        if (!plugin.combat().isInCombat(player)) return false;
        Messages.send(player, "combat-blocked",
                Placeholder.unparsed("seconds", String.valueOf(plugin.combat().remainingSeconds(player))));
        return true;
    }

    private void teleportNow(Player player) {
        Location spawn = plugin.worldManager().hubSpawn();
        if (spawn == null) {
            Messages.send(player, "world-unavailable");
            return;
        }
        player.teleportAsync(spawn, PlayerTeleportEvent.TeleportCause.PLUGIN).thenAccept(ok -> {
            if (ok) Messages.send(player, "hub-teleport");
        });
    }
}
