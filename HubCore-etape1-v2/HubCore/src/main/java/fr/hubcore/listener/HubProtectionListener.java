package fr.hubcore.listener;

import fr.hubcore.HubCore;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

/** Protege le monde du Hub : pas de construction, de degats, de faim, de mobs ni de meteo. */
public final class HubProtectionListener implements Listener {

    private final HubCore plugin;

    public HubProtectionListener(HubCore plugin) {
        this.plugin = plugin;
    }

    private boolean inHub(World world) {
        return world.getName().equals(plugin.worldManager().hubWorldName());
    }

    /** Seuls les admins (hubcore.build) en creatif peuvent modifier le Hub. */
    private boolean canBuild(Player player) {
        return player.hasPermission("hubcore.build") && player.getGameMode() == GameMode.CREATIVE;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (inHub(event.getBlock().getWorld()) && !canBuild(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (inHub(event.getBlock().getWorld()) && !canBuild(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (inHub(event.getPlayer().getWorld()) && !canBuild(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (inHub(event.getPlayer().getWorld()) && !canBuild(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && inHub(player.getWorld()) && !canBuild(player)) {
            event.setCancelled(true);
        }
    }

    /** Aucun degat dans le Hub ; la chute dans le vide ramene au point d'apparition. */
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !inHub(player.getWorld())) return;
        event.setCancelled(true);
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            Location spawn = plugin.worldManager().hubSpawn();
            if (spawn != null) {
                player.setFallDistance(0f);
                player.teleport(spawn);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFood(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player && inHub(player.getWorld())) {
            event.setCancelled(true);
        }
    }

    /** Seuls les PNJ du plugin (raison CUSTOM) peuvent apparaitre dans le Hub. */
    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (inHub(event.getLocation().getWorld())
                && event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeather(WeatherChangeEvent event) {
        if (inHub(event.getWorld()) && event.toWeatherState()) {
            event.setCancelled(true);
        }
    }
}
