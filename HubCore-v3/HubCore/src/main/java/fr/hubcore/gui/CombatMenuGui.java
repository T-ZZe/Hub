package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.combat.LimitedItem;
import fr.hubcore.combat.RestrictedItem;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import org.bukkit.Material;

/** /combat : menu principal avec un resume de chaque categorie. */
public final class CombatMenuGui extends Gui {

    public CombatMenuGui(HubCore plugin) {
        super(plugin, 3, "<gold><bold>Combat <dark_gray>» <gray>Menu");
    }

    @Override
    protected void build() {
        SettingsManager s = plugin.settings();
        fill(Items.filler());

        int banned = 0;
        for (RestrictedItem item : RestrictedItem.values()) {
            if (s.itemBanned(item)) banned++;
        }
        int limits = 0;
        for (LimitedItem item : LimitedItem.values()) {
            if (s.limitEnabled(item)) limits++;
        }

        set(10, Items.make(Material.DIAMOND_SWORD, "<gold><bold>Système de combat",
                "Activation, durée et sanction",
                "en cas de déconnexion.",
                "",
                "Combat : " + Items.state(s.combatEnabled()),
                "Durée : <white>" + s.combatDuration() + " s",
                "Sanction : <white>" + s.sanction().label(),
                "",
                "<yellow>Clic : <white>ouvrir"), e -> {
            click(e);
            new CombatSettingsGui(plugin).open(player(e));
        });

        set(12, Items.make(Material.BARRIER, "<red><bold>Objets interdits en combat",
                "Choisissez les objets qu'un joueur",
                "ne peut pas utiliser en combat.",
                "",
                "Objets interdits : <white>" + banned + "/" + RestrictedItem.values().length,
                "",
                "<yellow>Clic : <white>ouvrir"), e -> {
            click(e);
            new BannedItemsGui(plugin).open(player(e));
        });

        set(14, Items.make(Material.CHEST, "<aqua><bold>Limites d'inventaire",
                "Nombre maximum de certains objets",
                "qu'un joueur peut transporter.",
                "",
                "Limites actives : <white>" + limits + "/" + LimitedItem.values().length,
                "",
                "<yellow>Clic : <white>ouvrir"), e -> {
            click(e);
            new LimitsGui(plugin).open(player(e));
        });

        set(16, Items.make(Material.OBSIDIAN, "<light_purple><bold>Dimensions et entités",
                "Accès au Nether / à l'End et",
                "filtrage des entités extérieures.",
                "",
                "Nether : " + Items.state(s.netherEnabled()),
                "End : " + Items.state(s.endEnabled()),
                "Entités extérieures bloquées : " + Items.state(s.blockForeignEntities()),
                "",
                "<yellow>Clic : <white>ouvrir"), e -> {
            click(e);
            new DimensionsGui(plugin).open(player(e));
        });
    }
}
