package fr.hubcore.util;

import fr.hubcore.HubCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

/** Envoi de messages configurables (config.yml > messages) au format MiniMessage. */
public final class Messages {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static HubCore plugin;

    private Messages() {}

    public static void init(HubCore instance) {
        plugin = instance;
    }

    /** Message avec le prefix. */
    public static Component get(String key, TagResolver... resolvers) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        String raw = plugin.getConfig().getString("messages." + key, "<red>Message manquant : " + key);
        return MM.deserialize(prefix + raw, resolvers);
    }

    /** Message sans prefix (barre d'action...). */
    public static Component raw(String key, TagResolver... resolvers) {
        String raw = plugin.getConfig().getString("messages." + key, "<red>Message manquant : " + key);
        return MM.deserialize(raw, resolvers);
    }

    public static void send(CommandSender target, String key, TagResolver... resolvers) {
        target.sendMessage(get(key, resolvers));
    }

    public static Component parse(String miniMessage, TagResolver... resolvers) {
        return MM.deserialize(miniMessage, resolvers);
    }
}
