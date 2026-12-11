package fr.hubcore.listener;

import fr.hubcore.gui.Gui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

/** Securise les interfaces : aucun objet ne peut etre pris, deplace ou depose dedans. */
public final class GuiListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof Gui gui)) return;

        event.setCancelled(true); // bloque aussi shift-clic, touches numeriques, double-clic...
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (event.getClickedInventory() != top) return;
        gui.handleClick(event);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Gui) {
            event.setCancelled(true);
        }
    }
}
