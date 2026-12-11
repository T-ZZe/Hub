package fr.hubcore.listener;

import fr.hubcore.HubCore;
import fr.hubcore.combat.CombatManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

/** Place les joueurs en combat quand ils se frappent (corps a corps ou projectile). */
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

        combat.tag(victim);
        combat.tag(attacker);
        plugin.hubTeleporter().abort(victim, "teleport-cancelled-combat");
        plugin.hubTeleporter().abort(attacker, "teleport-cancelled-combat");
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
        plugin.combat().clear(event.getPlayer().getUniqueId());
    }
}
