package fr.hubcore.command;

import fr.hubcore.HubCore;
import fr.hubcore.gui.HardcoreGui;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /hardcore (interface) et /hardcore unban <joueur>. */
public final class HardcoreCommand implements TabExecutor {

    private final HubCore plugin;

    public HardcoreCommand(HubCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hubcore.hardcore")) {
            Messages.send(sender, "no-permission");
            return true;
        }

        if (args.length >= 1) {
            if (!args[0].equalsIgnoreCase("unban") || args.length < 2) {
                Messages.send(sender, "hardcore-usage");
                return true;
            }
            boolean ok = plugin.bans().unbanByName(args[1]);
            Messages.send(sender, ok ? "hardcore-unbanned" : "hardcore-not-banned",
                    Placeholder.unparsed("name", args[1]));
            return true;
        }

        if (!(sender instanceof Player player)) {
            Messages.send(sender, "players-only");
            return true;
        }
        new HardcoreGui(plugin).open(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (!sender.hasPermission("hubcore.hardcore")) return result;
        if (args.length == 1) {
            result.add("unban");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("unban")) {
            result.addAll(plugin.bans().bannedNames());
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        result.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return result;
    }
}
