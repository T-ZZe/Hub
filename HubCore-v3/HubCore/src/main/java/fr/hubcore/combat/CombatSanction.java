package fr.hubcore.combat;

import org.bukkit.Material;

/** Sanction appliquee a un joueur qui se deconnecte en combat. */
public enum CombatSanction {
    NONE("Aucune", Material.PAPER, "Rien ne se passe."),
    KILL("Tuer le joueur", Material.SKELETON_SKULL, "Le joueur est tué, son inventaire tombe au sol."),
    DROP_ITEMS("Lâcher l'inventaire", Material.CHEST, "Tout l'inventaire tombe au sol, le joueur survit.");

    private final String label;
    private final Material icon;
    private final String description;

    CombatSanction(String label, Material icon, String description) {
        this.label = label;
        this.icon = icon;
        this.description = description;
    }

    public String label() { return label; }
    public Material icon() { return icon; }
    public String description() { return description; }

    public CombatSanction next() {
        CombatSanction[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
