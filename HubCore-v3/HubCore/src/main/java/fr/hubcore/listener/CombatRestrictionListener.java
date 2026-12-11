package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.combat.RestrictedItem;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

/** Objets interdits en combat (reglables dans /combat > Objets interdits). */
public final class CombatRestrictionListener implements Listener {

    private final HubCore plugin;

    public CombatRestrictionListener(HubCore plugin) {
        this.plugin = plugin;
    }

    private boolean forbidden(Player player, RestrictedItem item) {
        return plugin.combat().isInCombat(player) && plugin.settings().itemBanned(item);
    }

    private void warn(Player player, RestrictedItem item) {
        player.sendActionBar(Messages.get("item-forbidden", Placeholder.unparsed("item", item.label())));
    }

    /** Trident, Minecart a TNT, Perles, Wind Charges : bloques au clic droit. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack stack = event.getItem();
        if (stack == null) return;

        RestrictedItem item = RestrictedItem.fromMaterial(stack.getType());
        if (item == null || !item.blockedOnUse()) return;

        Player player = event.getPlayer();
        if (forbidden(player, item)) {
            event.setUseItemInHand(Event.Result.DENY);
            warn(player, item);
        }
    }

    /** Mace : interdite pour frapper un joueur (des le premier coup). */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMaceHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker) || !(event.getEntity() instanceof Player)) return;
        if (!plugin.combat().enabled() || !plugin.combat().appliesIn(attacker.getWorld())) return;
        if (attacker.getInventory().getItemInMainHand().getType() != Material.MACE) return;

        if (plugin.settings().itemBanned(RestrictedItem.MACE)) {
            event.setCancelled(true);
            warn(attacker, RestrictedItem.MACE);
        }
    }

    /** Elytres : impossible de commencer a planer en combat. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player player) || !event.isGliding()) return;
        if (forbidden(player, RestrictedItem.ELYTRA)) {
            event.setCancelled(true);
            warn(player, RestrictedItem.ELYTRA);
        }
    }

    /** Perle deja lancee juste avant le combat : teleportation annulee. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPearl(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) return;
        Player player = event.getPlayer();
        if (forbidden(player, RestrictedItem.ENDER_PEARL)) {
            event.setCancelled(true);
            warn(player, RestrictedItem.ENDER_PEARL);
        }
    }
}
