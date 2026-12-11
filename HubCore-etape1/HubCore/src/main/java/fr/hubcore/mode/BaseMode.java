package fr.hubcore.mode;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

/** Implementation commune : un mode = un monde dedie configure dans config.yml. */
public abstract class BaseMode implements ServerMode {

    protected final HubCore plugin;
    private final String id;

    protected BaseMode(HubCore plugin, String id) {
        this.plugin = plugin;
        this.id = id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String displayName() {
        return plugin.getConfig().getString("modes." + id + ".display-name", id);
    }

    protected String worldName() {
        return plugin.getConfig().getString("modes." + id + ".world", id);
    }

    protected boolean isVoid() {
        return plugin.getConfig().getString("modes." + id + ".type", "VOID").equalsIgnoreCase("VOID");
    }

    @Override
    public void load() {
        plugin.worldManager().getOrCreate(worldName(), isVoid());
    }

    @Override
    public World world() {
        return Bukkit.getWorld(worldName());
    }

    @Override
    public Location spawn() {
        World world = world();
        return world == null ? null : world.getSpawnLocation().add(0.5, 0, 0.5);
    }

    @Override
    public void teleport(Player player) {
        Location spawn = spawn();
        if (spawn == null) {
            Messages.send(player, "world-unavailable");
            return;
        }
        player.teleportAsync(spawn, PlayerTeleportEvent.TeleportCause.PLUGIN).thenAccept(success -> {
            if (success) {
                onEnter(player);
            }
        });
    }

    /** Appele apres une teleportation reussie. A surcharger dans les modes (etapes suivantes). */
    protected void onEnter(Player player) {
        Messages.send(player, "teleported", Placeholder.parsed("mode", displayName()));
    }
}
