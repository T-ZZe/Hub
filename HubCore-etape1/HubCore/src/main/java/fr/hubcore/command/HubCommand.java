package fr.hubcore.command;

import fr.hubcore.HubCore;
import fr.hubcore.mode.ServerMode;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /hub, /hub npc <nom>, /hub remove <nom>, /hub reload */
public final class HubCommand implements TabExecutor {

    private final HubCore plugin;

    public HubCommand(HubCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            teleportToHub(sender);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "npc" -> createNpc(sender, args);
            case "remove" -> removeNpc(sender, args);
            case "reload" -> reload(sender);
            default -> Messages.send(sender, "usage");
        }
        return true;
    }

    private void teleportToHub(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.send(sender, "players-only");
            return;
        }
        Location spawn = plugin.worldManager().hubSpawn();
        if (spawn == null) {
            Messages.send(player, "world-unavailable");
            return;
        }
        player.teleportAsync(spawn, PlayerTeleportEvent.TeleportCause.PLUGIN)
                .thenAccept(ok -> {
                    if (ok) Messages.send(player, "hub-teleport");
                });
    }

    private void createNpc(CommandSender sender, String[] args) {
        if (!sender.hasPermission("hubcore.npc")) {
            Messages.send(sender, "no-permission");
            return;
        }
        if (!(sender instanceof Player player)) {
            Messages.send(sender, "players-only");
            return;
        }
        if (args.length < 2) {
            Messages.send(player, "usage");
            return;
        }
        ServerMode mode = plugin.modeManager().get(args[1]);
        if (mode == null) {
            unknownMode(player, args[1]);
            return;
        }
        if (!player.getWorld().equals(plugin.worldManager().hubWorld())) {
            Messages.send(player, "not-in-hub");
            return;
        }
        plugin.npcManager().create(mode.id(), player.getLocation());
        Messages.send(player, "npc-created", Placeholder.unparsed("name", mode.id()));
    }

    private void removeNpc(CommandSender sender, String[] args) {
        if (!sender.hasPermission("hubcore.npc")) {
            Messages.send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            Messages.send(sender, "usage");
            return;
        }
        String id = args[1].toLowerCase(Locale.ROOT);
        if (plugin.npcManager().remove(id)) {
            Messages.send(sender, "npc-removed", Placeholder.unparsed("name", id));
        } else {
            Messages.send(sender, "npc-not-found", Placeholder.unparsed("name", id));
        }
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("hubcore.reload")) {
            Messages.send(sender, "no-permission");
            return;
        }
        plugin.reloadConfig();
        plugin.npcManager().respawnAll();
        Messages.send(sender, "reloaded");
    }

    private void unknownMode(CommandSender sender, String given) {
        Messages.send(sender, "unknown-mode",
                Placeholder.unparsed("name", given),
                Placeholder.unparsed("list", String.join(", ", plugin.modeManager().ids())));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            if (sender.hasPermission("hubcore.npc")) {
                result.add("npc");
                result.add("remove");
            }
            if (sender.hasPermission("hubcore.reload")) {
                result.add("reload");
            }
        } else if (args.length == 2 && sender.hasPermission("hubcore.npc")
                && (args[0].equalsIgnoreCase("npc") || args[0].equalsIgnoreCase("remove"))) {
            result.addAll(plugin.modeManager().ids());
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        result.removeIf(s -> !s.startsWith(prefix));
        return result;
    }
}
