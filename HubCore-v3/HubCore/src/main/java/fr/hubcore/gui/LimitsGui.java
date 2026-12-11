package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.combat.LimitedItem;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import org.bukkit.Material;

/** Limites d'inventaire : activer/desactiver et regler la quantite maximale de chaque objet. */
public final class LimitsGui extends Gui {

    public LimitsGui(HubCore plugin) {
        super(plugin, 6, "<aqua><bold>Limites <dark_gray>» <gray>Inventaire");
    }

    @Override
    protected void build() {
        SettingsManager s = plugin.settings();
        fill(Items.filler());

        set(4, Items.make(Material.BOOK, "<gold>Limites d'inventaire",
                "Nombre maximum d'objets qu'un joueur",
                "peut porter dans le monde Hardcore.",
                "",
                "<yellow>Clic sur l'objet : <white>activer / désactiver",
                "<yellow>Boutons : <white>ajuster la quantité maximale"));

        int row = 1;
        for (LimitedItem item : LimitedItem.values()) {
            int base = row++ * 9;
            boolean on = s.limitEnabled(item);
            int max = s.limitMax(item);

            set(base + 1, Items.make(item.icon(), 1, on,
                    "<yellow>" + item.label() + " <dark_gray>» " + Items.state(on),
                    "Maximum : <white>" + max,
                    on ? "La limite est appliquée." : "Aucune limite (illimité).",
                    "",
                    "<yellow>Clic : <white>activer / désactiver la limite"), e -> {
                click(e);
                s.setLimitEnabled(item, !on);
                refresh();
            });

            adjustButton(base + 2, item, -5);
            adjustButton(base + 3, item, -1);

            set(base + 4, Items.make(on ? Material.PAPER : Material.GRAY_DYE, Math.max(1, Math.min(max, 64)), false,
                    (on ? "<green>" : "<gray>") + "Maximum : <white>" + max,
                    on ? "Limite active." : "Limite désactivée."));

            adjustButton(base + 5, item, 1);
            adjustButton(base + 6, item, 5);
        }

        set(49, Items.make(Material.ARROW, "<yellow>← Retour au menu"), e -> {
            click(e);
            new CombatMenuGui(plugin).open(player(e));
        });
    }

    private void adjustButton(int slot, LimitedItem item, int delta) {
        boolean plus = delta > 0;
        set(slot, Items.make(plus ? Material.LIME_CONCRETE : Material.RED_CONCRETE, Math.abs(delta), false,
                (plus ? "<green>+ " : "<red>- ") + Math.abs(delta),
                (plus ? "Augmente" : "Diminue") + " le maximum de " + Math.abs(delta) + ".",
                "(0 à " + SettingsManager.MAX_LIMIT + ")",
                "",
                "<yellow>Clic : <white>appliquer"), e -> {
            click(e);
            plugin.settings().setLimitMax(item, plugin.settings().limitMax(item) + delta);
            refresh();
        });
    }
}
