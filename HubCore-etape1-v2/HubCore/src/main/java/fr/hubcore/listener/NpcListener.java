package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.mode.ServerMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Interaction avec les PNJ (clic droit = teleportation) et protection contre les degats. */
public final class NpcListener implements Listener {

    private final HubCore plugin;
    private final Map<UUID, Long> lastClick = new HashMap<>();

    public NpcListener(HubCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEntityEvent event) {
        handle(event.getPlayer(), event.getRightClicked(), event.getHand(), event);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteractAt(PlayerInteractAtEntityEvent event) {
        handle(event.getPlayer(), event.getRightClicked(), event.getHand(), event);
    }

    private void handle(Player player, Entity clicked, EquipmentSlot hand, Cancellable event) {
        String id = plugin.npcManager().idOf(clicked);
        if (id == null) return;

        event.setCancelled(true); // empeche aussi name tags, selles, etc.
        if (hand != EquipmentSlot.HAND) return;

        // Anti-spam
        long now = System.currentTimeMillis();
        long cooldown = plugin.getConfig().getLong("npcs.click-cooldown-ms", 1000L);
        Long last = lastClick.get(player.getUniqueId());
        if (last != null && now - last < cooldown) return;
        lastClick.put(player.getUniqueId(), now);

        ServerMode mode = plugin.modeManager().get(id);
        if (mode != null) {
            mode.teleport(player);
        }
    }

    /** Les PNJ ne peuvent subir aucun degat (coups, feu, explosions...). */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent event) {
        if (plugin.npcManager().isNpc(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastClick.remove(event.getPlayer().getUniqueId());
    }
}
