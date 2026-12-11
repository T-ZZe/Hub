package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.combat.CombatSanction;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import org.bukkit.Material;

/** Activation du combat, duree et sanction de deconnexion. */
public final class CombatSettingsGui extends Gui {

    public CombatSettingsGui(HubCore plugin) {
        super(plugin, 3, "<gold><bold>Combat <dark_gray>» <gray>Réglages");
    }

    @Override
    protected void build() {
        SettingsManager s = plugin.settings();
        fill(Items.filler());

        boolean enabled = s.combatEnabled();
        set(10, Items.make(enabled ? Material.LIME_DYE : Material.GRAY_DYE, 1, enabled,
                "<yellow>Système de combat : " + Items.state(enabled),
                "Quand un joueur en attaque un autre,",
                "il entre en combat pendant la durée choisie.",
                "",
                "<yellow>Clic : <white>activer / désactiver"), e -> {
            click(e);
            s.setCombatEnabled(!enabled);
            refresh();
        });

        int current = s.combatDuration();
        int slot = 12;
        for (int seconds : SettingsManager.COMBAT_DURATIONS) {
            boolean selected = seconds == current;
            set(slot++, Items.make(Material.CLOCK, seconds, selected,
                    (selected ? "<green>" : "<yellow>") + seconds + " secondes",
                    "Durée du combat après un coup.",
                    "",
                    selected ? "<green>▶ Durée sélectionnée" : "<yellow>Clic : <white>choisir"), e -> {
                click(e);
                s.setCombatDuration(seconds);
                refresh();
            });
        }

        CombatSanction sanction = s.sanction();
        set(16, Items.make(sanction.icon(), 1, true,
                "<red>Sanction à la déconnexion : <white>" + sanction.label(),
                sanction.description(),
                "",
                "<dark_gray>Appliquée si un joueur quitte en combat.",
                "<dark_gray>En Hardcore, être tué entraîne le bannissement.",
                "",
                "<yellow>Clic : <white>changer de sanction"), e -> {
            click(e);
            s.setSanction(sanction.next());
            refresh();
        });

        set(22, Items.make(Material.ARROW, "<yellow>← Retour au menu"), e -> {
            click(e);
            new CombatMenuGui(plugin).open(player(e));
        });
    }
}
