package fr.hubcore.combat;

import org.bukkit.Material;

/** Objets pouvant etre interdits pendant un combat. */
public enum RestrictedItem {
    MACE("mace", Material.MACE, "Mace", "Interdit de frapper un joueur avec la Mace.", false),
    TNT_MINECART("tnt_minecart", Material.TNT_MINECART, "Minecart à TNT", "Interdit de poser un Minecart à TNT.", true),
    TRIDENT("trident", Material.TRIDENT, "Trident", "Interdit de lancer le Trident (et Impulsion).", true),
    ELYTRA("elytra", Material.ELYTRA, "Élytres", "Interdit de planer avec les Élytres.", false),
    ENDER_PEARL("ender_pearl", Material.ENDER_PEARL, "Perles de l'Ender", "Interdit de lancer des Perles de l'Ender.", true),
    WIND_CHARGE("wind_charge", Material.WIND_CHARGE, "Wind Charges", "Interdit de lancer des Wind Charges.", true);

    private final String key;
    private final Material material;
    private final String label;
    private final String description;
    private final boolean blockedOnUse;

    RestrictedItem(String key, Material material, String label, String description, boolean blockedOnUse) {
        this.key = key;
        this.material = material;
        this.label = label;
        this.description = description;
        this.blockedOnUse = blockedOnUse;
    }

    public String key() { return key; }
    public Material material() { return material; }
    public String label() { return label; }
    public String description() { return description; }

    /** true = bloque via le clic droit (lancer/poser) ; false = gere par un evenement dedie (Mace, Elytres). */
    public boolean blockedOnUse() { return blockedOnUse; }

    public static RestrictedItem fromMaterial(Material material) {
        for (RestrictedItem item : values()) {
            if (item.material == material) return item;
        }
        return null;
    }
}
