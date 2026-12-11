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

    /** Monde principal (ex: hardcore) ou dimensions annexes nommees <monde>_xxx (ex: hardcore_nether). */
    @Override
    public boolean ownsWorld(World world) {
        String name = world.getName();
        String base = worldName();
        return name.equals(base) || name.startsWith(base + "_");
    }

    @Override
    public int playerCount() {
        int count = 0;
        for (World world : Bukkit.getWorlds()) {
            if (ownsWorld(world)) {
                count += world.getPlayers().size();
            }
        }
        return count;
    }

    @Override
    public void teleport(Player player) {
        Location target = restorePosition() ? plugin.positions().get(id, player.getUniqueId()) : null;
        if (target == null) {
            target = spawn();
        }
        if (target == null) {
            Messages.send(player, "world-unavailable");
            return;
        }
        player.teleportAsync(target, PlayerTeleportEvent.TeleportCause.PLUGIN).thenAccept(success -> {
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
