package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.combat.LimitedItem;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Limites d'inventaire : refuse les ramassages en trop et verifie apres fermeture d'un conteneur. */
public final class LimitListener implements Listener {

    private final HubCore plugin;
    private final Map<UUID, Long> lastWarning = new HashMap<>();

    public LimitListener(HubCore plugin) {
        this.plugin = plugin;
    }

    private boolean active(Player player) {
        return plugin.settings().anyLimitEnabled() && plugin.limiter().applies(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player) || !active(player)) return;

        LimitedItem exceeded = plugin.limiter().wouldExceed(player, event.getItem().getItemStack());
        if (exceeded == null) return;

        event.setCancelled(true);
        long now = System.currentTimeMillis();
        Long last = lastWarning.get(player.getUniqueId());
        if (last == null || now - last > 2000L) {
            lastWarning.put(player.getUniqueId(), now);
            player.sendActionBar(Messages.get("limit-pickup",
                    Placeholder.unparsed("max", String.valueOf(plugin.settings().limitMax(exceeded))),
                    Placeholder.unparsed("item", exceeded.label())));
        }
    }

    /** Coffre, shulker, etc. : on verifie l'inventaire un tick apres la fermeture. */
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player) || !active(player)) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) plugin.limiter().enforce(player);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastWarning.remove(event.getPlayer().getUniqueId());
    }
}
