package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.mode.HardcoreMode;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import org.bukkit.Material;

/** Acces au Nether / a l'End et filtrage des entites exterieures. */
public final class DimensionsGui extends Gui {

    public DimensionsGui(HubCore plugin) {
        super(plugin, 3, "<light_purple><bold>Dimensions <dark_gray>» <gray>Entités");
    }

    @Override
    protected void build() {
        SettingsManager s = plugin.settings();
        fill(Items.filler());

        boolean nether = s.netherEnabled();
        set(10, Items.make(Material.NETHERRACK, 1, nether,
                "<red>Nether : " + Items.state(nether),
                "Autorise ou interdit l'accès au Nether",
                "depuis le monde Hardcore.",
                "",
                "<dark_gray>Si désactivé, les joueurs présents sont",
                "<dark_gray>ramenés au spawn du Hardcore.",
                "",
                "<yellow>Clic : <white>activer / désactiver"), e -> {
            click(e);
            s.setNetherEnabled(!nether);
            if (nether) {
                HardcoreMode hc = plugin.modeManager().hardcore();
                if (hc != null) hc.evacuate(hc.netherWorld());
            }
            refresh();
        });

        boolean end = s.endEnabled();
        set(12, Items.make(Material.END_STONE, 1, end,
                "<light_purple>End : " + Items.state(end),
                "Autorise ou interdit l'accès à l'End",
                "depuis le monde Hardcore.",
                "",
                "<dark_gray>Si désactivé, les joueurs présents sont",
                "<dark_gray>ramenés au spawn du Hardcore.",
                "",
                "<yellow>Clic : <white>activer / désactiver"), e -> {
            click(e);
            s.setEndEnabled(!end);
            if (end) {
                HardcoreMode hc = plugin.modeManager().hardcore();
                if (hc != null) hc.evacuate(hc.endWorld());
            }
            refresh();
        });

        boolean foreign = s.blockForeignEntities();
        set(14, Items.make(Material.ZOMBIE_HEAD, 1, foreign,
                "<gold>Entités extérieures bloquées : " + Items.state(foreign),
                "Empêche les entités venant d'un autre monde",
                "ou d'une autre dimension d'entrer dans",
                "le monde Hardcore.",
                "",
                "<dark_gray>Types précis à bloquer : config.yml",
                "<dark_gray>(combat.blocked-entities).",
                "",
                "<yellow>Clic : <white>activer / désactiver"), e -> {
            click(e);
            s.setBlockForeignEntities(!foreign);
            refresh();
        });

        set(22, Items.make(Material.ARROW, "<yellow>← Retour au menu"), e -> {
            click(e);
            new CombatMenuGui(plugin).open(player(e));
        });
    }
}
