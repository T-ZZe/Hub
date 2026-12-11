package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.mode.HardcoreMode;
import fr.hubcore.mode.ServerMode;
import fr.hubcore.util.Messages;
import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

/**
 * Portails du Hardcore (Nether/End dedies), interdiction d'acces selon /combat,
 * et filtrage des entites exterieures. Ne concerne QUE les mondes du Hardcore.
 */
public final class DimensionListener implements Listener {

    private final HubCore plugin;

    public DimensionListener(HubCore plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------ joueurs

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        TeleportCause cause = event.getCause();
        if (cause != TeleportCause.NETHER_PORTAL && cause != TeleportCause.END_PORTAL) return;

        Location from = event.getFrom();
        HardcoreMode hardcore = plugin.modeManager().hardcore();
        if (hardcore == null || !hardcore.ownsWorld(from.getWorld())) return;

        Player player = event.getPlayer();
        World.Environment env = from.getWorld().getEnvironment();

        if (cause == TeleportCause.NETHER_PORTAL) {
            if (env == World.Environment.NORMAL) {
                if (!plugin.settings().netherEnabled()) {
                    deny(event, player, "nether-disabled");
                    return;
                }
                World nether = hardcore.netherWorld();
                if (nether == null) {
                    deny(event, player, "world-unavailable");
                    return;
                }
                event.setTo(scaled(from, nether, 1.0 / 8.0, 120));
                event.setCanCreatePortal(true);
            } else if (env == World.Environment.NETHER) {
                World overworld = hardcore.world();
                if (overworld == null) {
                    deny(event, player, "world-unavailable");
                    return;
                }
                event.setTo(scaled(from, overworld, 8.0, overworld.getMaxHeight() - 2));
                event.setCanCreatePortal(true);
            }
        } else { // END_PORTAL
            if (env == World.Environment.NORMAL) {
                if (!plugin.settings().endEnabled()) {
                    deny(event, player, "end-disabled");
                    return;
                }
                World end = hardcore.endWorld();
                if (end == null) {
                    deny(event, player, "world-unavailable");
                    return;
                }
                hardcore.ensureEndPlatform(end);
                event.setTo(new Location(end, 100.5, 49, 0.5, 90f, 0f));
            } else if (env == World.Environment.THE_END) {
                Location back = hardcore.spawn();
                if (back != null) event.setTo(back);
            }
        }
    }

    private void deny(PlayerPortalEvent event, Player player, String messageKey) {
        event.setCancelled(true);
        Messages.send(player, messageKey);
    }

    private Location scaled(Location from, World target, double factor, int maxY) {
        double y = Math.max(target.getMinHeight() + 1, Math.min(maxY, from.getY()));
        return new Location(target, from.getX() * factor, y, from.getZ() * factor, from.getYaw(), from.getPitch());
    }

    // ------------------------------------------------------------ entites (portails)

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Player) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        HardcoreMode hardcore = plugin.modeManager().hardcore();
        if (hardcore == null) return;

        if (hardcore.ownsWorld(from.getWorld())) {
            // Entite qui quitte un monde Hardcore par un portail
            if (isBlockedType(entity)) {
                event.setCancelled(true);
                return;
            }
            World.Environment env = from.getWorld().getEnvironment();
            if (event.getPortalType() != PortalType.NETHER) {
                event.setCancelled(true); // pas de transfert via les portails de l'End
                return;
            }
            if (env == World.Environment.NORMAL) {
                World nether = hardcore.netherWorld();
                if (!plugin.settings().netherEnabled() || nether == null) {
                    event.setCancelled(true);
                    return;
                }
                event.setTo(scaled(from, nether, 1.0 / 8.0, 120));
            } else if (env == World.Environment.NETHER) {
                World overworld = hardcore.world();
                // Retour vers le Hardcore depuis une autre dimension = entite exterieure
                if (overworld == null || plugin.settings().blockForeignEntities()) {
                    event.setCancelled(true);
                    return;
                }
                event.setTo(scaled(from, overworld, 8.0, overworld.getMaxHeight() - 2));
            } else {
                event.setCancelled(true);
            }
        } else if (to != null && to.getWorld() != null) {
            // Entite d'un autre monde qui tente d'entrer dans le Hardcore
            ServerMode target = plugin.modeManager().byWorld(to.getWorld());
            if (target instanceof HardcoreMode && plugin.settings().blockForeignEntities()) {
                event.setCancelled(true);
            }
        }
    }

    // ------------------------------------------------------------ entites (teleportations)

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityTeleport(EntityTeleportEvent event) {
        if (event instanceof EntityPortalEvent || event.getEntity() instanceof Player) return;

        Location to = event.getTo();
        if (to == null || to.getWorld() == null) return;
        World fromWorld = event.getFrom().getWorld();
        if (fromWorld == null || fromWorld.equals(to.getWorld())) return;

        HardcoreMode hardcore = plugin.modeManager().hardcore();
        if (hardcore == null || !hardcore.ownsWorld(to.getWorld())) return;

        boolean enteringOverworld = to.getWorld().equals(hardcore.world());
        if ((enteringOverworld && plugin.settings().blockForeignEntities()) || isBlockedType(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    private boolean isBlockedType(Entity entity) {
        String type = entity.getType().name();
        for (String blocked : plugin.getConfig().getStringList("combat.blocked-entities")) {
            if (blocked.equalsIgnoreCase(type)) return true;
        }
        return false;
    }
}
