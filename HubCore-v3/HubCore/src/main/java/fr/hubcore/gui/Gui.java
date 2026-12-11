package fr.hubcore.gui;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Base de toutes les interfaces. Chaque interface est son propre InventoryHolder,
 * ce qui permet de la reconnaitre de facon fiable dans GuiListener.
 */
public abstract class Gui implements InventoryHolder {

    protected final HubCore plugin;
    private final Inventory inventory;
    private final Map<Integer, Consumer<InventoryClickEvent>> actions = new HashMap<>();

    protected Gui(HubCore plugin, int rows, String title) {
        this.plugin = plugin;
        this.inventory = Bukkit.createInventory(this, rows * 9, Messages.parse(title));
    }

    /** Remplit l'inventaire (appele a chaque ouverture et rafraichissement). */
    protected abstract void build();

    public final void open(Player player) {
        refresh();
        player.openInventory(inventory);
    }

    public final void refresh() {
        inventory.clear();
        actions.clear();
        build();
    }

    protected final void set(int slot, ItemStack item) {
        inventory.setItem(slot, item);
    }

    protected final void set(int slot, ItemStack item, Consumer<InventoryClickEvent> action) {
        inventory.setItem(slot, item);
        actions.put(slot, action);
    }

    protected final void fill(ItemStack filler) {
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, filler);
        }
    }

    protected final Player player(InventoryClickEvent event) {
        return (Player) event.getWhoClicked();
    }

    protected final void click(InventoryClickEvent event) {
        Player player = player(event);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.2f);
    }

    public final void handleClick(InventoryClickEvent event) {
        Consumer<InventoryClickEvent> action = actions.get(event.getSlot());
        if (action != null) {
            action.accept(event);
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
