package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.combat.CombatManager;
import fr.hubcore.combat.CombatSanction;
import fr.hubcore.combat.RestrictedItem;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

/** Entree en combat, fin de combat a la mort et sanction en cas de deconnexion. */
public final class CombatListener implements Listener {

    private final HubCore plugin;

    public CombatListener(HubCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null || attacker.equals(victim)) return;

        CombatManager combat = plugin.combat();
        if (!combat.enabled() || !combat.appliesIn(victim.getWorld())) return;

        for (Player player : new Player[]{victim, attacker}) {
            combat.tag(player);
            plugin.hubTeleporter().abort(player, "teleport-cancelled-combat");
            // Elytres interdites : on arrete le vol en cours
            if (player.isGliding() && plugin.settings().itemBanned(RestrictedItem.ELYTRA)) {
                player.setGliding(false);
            }
        }
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) return player;
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        plugin.combat().clear(event.getEntity().getUniqueId());
    }

    /** Deconnexion en combat : sanction configuree dans /combat. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent event) {
        if (Bukkit.isStopping()) return; // arret du serveur : pas de sanction
        if (event.getReason() == PlayerQuitEvent.QuitReason.KICKED) return;

        Player player = event.getPlayer();
        CombatManager combat = plugin.combat();
        if (!combat.isInCombat(player)) return;

        CombatSanction sanction = plugin.settings().sanction();
        combat.clear(player.getUniqueId());
        if (sanction == CombatSanction.NONE) return;

        for (Player other : player.getWorld().getPlayers()) {
            Messages.send(other, "combat-quit", Placeholder.unparsed("player", player.getName()));
        }

        if (sanction == CombatSanction.KILL) {
            player.setHealth(0.0);
        } else if (sanction == CombatSanction.DROP_ITEMS) {
            for (ItemStack stack : player.getInventory().getContents()) {
                if (stack != null && !stack.getType().isAir()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), stack);
                }
            }
            player.getInventory().clear();
        }
    }
}
