package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.combat.RestrictedItem;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.util.Items;
import org.bukkit.Material;

/** Un bouton par objet : interdit ou autorise pendant un combat. */
public final class BannedItemsGui extends Gui {

    private static final int[] ITEM_SLOTS = {10, 11, 12, 14, 15, 16};

    public BannedItemsGui(HubCore plugin) {
        super(plugin, 4, "<red><bold>Objets interdits <dark_gray>» <gray>En combat");
    }

    @Override
    protected void build() {
        SettingsManager s = plugin.settings();
        fill(Items.filler());

        RestrictedItem[] items = RestrictedItem.values();
        for (int i = 0; i < items.length; i++) {
            RestrictedItem item = items[i];
            boolean banned = s.itemBanned(item);
            int slot = ITEM_SLOTS[i];

            var action = (java.util.function.Consumer<org.bukkit.event.inventory.InventoryClickEvent>) e -> {
                click(e);
                s.setItemBanned(item, !banned);
                refresh();
            };

            set(slot, Items.make(item.material(), 1, banned,
                    "<yellow>" + item.label(),
                    item.description(),
                    "",
                    "Statut : " + (banned ? "<red>INTERDIT en combat" : "<green>AUTORISÉ"),
                    "",
                    "<yellow>Clic : <white>interdire / autoriser"), action);

            set(slot + 9, Items.make(banned ? Material.RED_STAINED_GLASS_PANE : Material.LIME_STAINED_GLASS_PANE,
                    (banned ? "<red>Interdit" : "<green>Autorisé"),
                    "<yellow>Clic : <white>changer"), action);
        }

        set(31, Items.make(Material.ARROW, "<yellow>← Retour au menu"), e -> {
            click(e);
            new CombatMenuGui(plugin).open(player(e));
        });
    }
}
