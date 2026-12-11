package fr.hubcore.command;

import fr.hubcore.HubCore;
import fr.hubcore.gui.CombatMenuGui;
import fr.hubcore.util.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /combat : ouvre le menu de configuration du combat. */
public final class CombatCommand implements CommandExecutor {

    private final HubCore plugin;

    public CombatCommand(HubCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hubcore.combat")) {
            Messages.send(sender, "no-permission");
            return true;
        }
        if (!(sender instanceof Player player)) {
            Messages.send(sender, "players-only");
            return true;
        }
        new CombatMenuGui(plugin).open(player);
        return true;
    }
}
