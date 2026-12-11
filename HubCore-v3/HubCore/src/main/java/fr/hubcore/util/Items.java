package fr.hubcore.util;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** Fabrique d'items pour les interfaces (noms/descriptions en MiniMessage, sans italique). */
public final class Items {

    private Items() {}

    public static ItemStack make(Material material, String name, String... lore) {
        return make(material, 1, false, name, lore);
    }

    public static ItemStack make(Material material, int amount, boolean glow, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        item.setAmount(Math.max(1, Math.min(amount, item.getMaxStackSize())));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Messages.parse("<!italic>" + name));
        List<Component> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(Messages.parse("<!italic><gray>" + line));
        }
        meta.lore(lines);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        if (glow) {
            meta.setEnchantmentGlintOverride(true);
        }
        item.setItemMeta(meta);
        return item;
    }

    /** Vitre grise sans texte pour remplir les vides. */
    public static ItemStack filler() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.empty());
        meta.setHideTooltip(true);
        item.setItemMeta(meta);
        return item;
    }

    public static String state(boolean on) {
        return on ? "<green>ACTIVÉ" : "<red>DÉSACTIVÉ";
    }
}
