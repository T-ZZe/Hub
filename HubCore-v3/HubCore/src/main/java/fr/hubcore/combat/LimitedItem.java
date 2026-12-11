package fr.hubcore.combat;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

/** Objets dont la quantite dans l'inventaire peut etre limitee. */
public enum LimitedItem {
    TOTEM("totem", Material.TOTEM_OF_UNDYING, "Totems d'immortalité", 3),
    WIND_CHARGE("wind_charge", Material.WIND_CHARGE, "Wind Charges", 16),
    ENDER_PEARL("ender_pearl", Material.ENDER_PEARL, "Perles de l'Ender", 16),
    STRENGTH_II("strength_ii", Material.POTION, "Potions de Force II", 2);

    private final String key;
    private final Material icon;
    private final String label;
    private final int defaultMax;

    LimitedItem(String key, Material icon, String label, int defaultMax) {
        this.key = key;
        this.icon = icon;
        this.label = label;
        this.defaultMax = defaultMax;
    }

    public String key() { return key; }
    public Material icon() { return icon; }
    public String label() { return label; }
    public int defaultMax() { return defaultMax; }

    public boolean matches(ItemStack stack) {
        Material type = stack.getType();
        if (this != STRENGTH_II) {
            return type == icon;
        }
        // Potions (normale, jetable, persistante) de Force II
        if (type != Material.POTION && type != Material.SPLASH_POTION && type != Material.LINGERING_POTION) {
            return false;
        }
        if (!(stack.getItemMeta() instanceof PotionMeta meta)) {
            return false;
        }
        if (meta.getBasePotionType() == PotionType.STRONG_STRENGTH) {
            return true;
        }
        for (PotionEffect effect : meta.getCustomEffects()) {
            if (effect.getType().equals(PotionEffectType.STRENGTH) && effect.getAmplifier() >= 1) {
                return true;
            }
        }
        return false;
    }
}
