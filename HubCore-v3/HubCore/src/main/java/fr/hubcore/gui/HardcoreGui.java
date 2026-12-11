package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import fr.hubcore.util.TimeUtil;
import org.bukkit.Material;

/** /hardcore : duree du bannissement apres une mort en Hardcore. */
public final class HardcoreGui extends Gui {

    public HardcoreGui(HubCore plugin) {
        super(plugin, 3, "<dark_red><bold>Hardcore <dark_gray>» <gray>Bannissement");
    }

    @Override
    protected void build() {
        SettingsManager settings = plugin.settings();
        int hours = settings.banHours();

        fill(Items.filler());

        adjustButton(10, -24, "- 1 jour", hours);
        adjustButton(11, -6, "- 6 heures", hours);
        adjustButton(12, -1, "- 1 heure", hours);

        set(13, Items.make(Material.CLOCK, 1, true, "<gold><bold>Durée du bannissement",
                "<white>" + TimeUtil.formatHours(hours),
                "<dark_gray>(" + hours + " heures)",
                "",
                "Un joueur qui meurt dans le monde",
                "Hardcore est banni pendant cette durée."));

        adjustButton(14, 1, "+ 1 heure", hours);
        adjustButton(15, 6, "+ 6 heures", hours);
        adjustButton(16, 24, "+ 1 jour", hours);

        set(22, Items.make(Material.ARROW, "<yellow>Valeur par défaut",
                "Remet la durée à <white>" + TimeUtil.formatHours(SettingsManager.DEFAULT_BAN_HOURS) + "<gray>.",
                "",
                "<yellow>Clic : <white>réinitialiser"), event -> {
            click(event);
            settings.setBanHours(SettingsManager.DEFAULT_BAN_HOURS);
            refresh();
        });
    }

    private void adjustButton(int slot, int delta, String label, int current) {
        boolean plus = delta > 0;
        int target = current + delta;
        boolean atLimit = plus ? current >= SettingsManager.MAX_BAN_HOURS : current <= SettingsManager.MIN_BAN_HOURS;
        set(slot, Items.make(plus ? Material.LIME_CONCRETE : Material.RED_CONCRETE, Math.abs(delta), false,
                (plus ? "<green>" : "<red>") + label,
                plus ? "Augmente la durée du bannissement." : "Réduit la durée du bannissement.",
                atLimit ? "<red>Limite atteinte (1 heure min, 1 an max)." : "Nouvelle durée : <white>" + TimeUtil.formatHours(Math.max(1, target)),
                "",
                "<yellow>Clic : <white>appliquer"), event -> {
            click(event);
            plugin.settings().setBanHours(plugin.settings().banHours() + delta);
            refresh();
        });
    }
}
