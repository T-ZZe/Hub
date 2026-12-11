package fr.hubcore.combat;

import fr.hubcore.HubCore;
import fr.hubcore.util.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Container;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Limites d'inventaire : compte les objets (y compris dans les shulker boxes et bundles,
 * pour eviter les contournements) et lache l'exces au sol.
 */
public final class InventoryLimiter {

    private final HubCore plugin;

    public InventoryLimiter(HubCore plugin) {
        this.plugin = plugin;
    }

    /** Tache periodique (1 fois par seconde) : verifie les joueurs des modes concernes. */
    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.settings().anyLimitEnabled()) return;
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (applies(player)) enforce(player);
            }
        }, 40L, 20L);
    }

    /** La limite s'applique-t-elle a ce joueur ? (mode concerne, ni creatif ni spectateur) */
    public boolean applies(Player player) {
        GameMode gm = player.getGameMode();
        return gm != GameMode.CREATIVE && gm != GameMode.SPECTATOR
                && plugin.combat().appliesIn(player.getWorld());
    }

    public int count(Player player, LimitedItem item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            total += countIn(stack, item);
        }
        return total;
    }

    private int countIn(ItemStack stack, LimitedItem item) {
        if (stack == null || stack.getType().isAir()) return 0;
        int own = item.matches(stack) ? stack.getAmount() : 0;
        return own + nested(stack, item);
    }

    /** Objets caches dans un shulker box ou un bundle. */
    private int nested(ItemStack stack, LimitedItem item) {
        if (!stack.hasItemMeta()) return 0;
        ItemMeta meta = stack.getItemMeta();
        int total = 0;
        if (meta instanceof BlockStateMeta blockMeta && blockMeta.hasBlockState()
                && blockMeta.getBlockState() instanceof Container container) {
            for (ItemStack inner : container.getInventory().getContents()) {
                total += countIn(inner, item);
            }
        }
        if (meta instanceof BundleMeta bundle) {
            for (ItemStack inner : bundle.getItems()) {
                total += countIn(inner, item);
            }
        }
        return total;
    }

    /** Retourne la limite qui serait depassee en ramassant cet objet, ou null. */
    public LimitedItem wouldExceed(Player player, ItemStack incoming) {
        for (LimitedItem item : LimitedItem.values()) {
            if (!plugin.settings().limitEnabled(item)) continue;
            int add = countIn(incoming, item);
            if (add > 0 && count(player, item) + add > plugin.settings().limitMax(item)) {
                return item;
            }
        }
        return null;
    }

    /** Lache l'exces d'objets au sol. */
    public void enforce(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (LimitedItem item : LimitedItem.values()) {
            if (!plugin.settings().limitEnabled(item)) continue;
            int max = plugin.settings().limitMax(item);
            int total = count(player, item);
            if (total <= max) continue;

            ItemStack[] contents = inventory.getContents();

            // 1) objets "libres" d'abord
            for (int i = contents.length - 1; i >= 0 && total > max; i--) {
                ItemStack stack = contents[i];
                if (stack == null || !item.matches(stack)) continue;
                int remove = Math.min(stack.getAmount(), total - max);
                ItemStack dropped = stack.clone();
                dropped.setAmount(remove);
                drop(player, dropped);
                total -= remove;
                if (remove >= stack.getAmount()) {
                    inventory.setItem(i, null);
                } else {
                    stack.setAmount(stack.getAmount() - remove);
                    inventory.setItem(i, stack);
                }
            }

            // 2) si l'exces est cache dans des shulker boxes / bundles : on lache le contenant
            for (int i = contents.length - 1; i >= 0 && total > max; i--) {
                ItemStack stack = inventory.getItem(i);
                if (stack == null || stack.getType().isAir()) continue;
                int inside = nested(stack, item);
                if (inside > 0) {
                    drop(player, stack.clone());
                    inventory.setItem(i, null);
                    total -= inside;
                }
            }

            Messages.send(player, "limit-dropped",
                    Placeholder.unparsed("item", item.label()),
                    Placeholder.unparsed("max", String.valueOf(max)));
        }
    }

    private void drop(Player player, ItemStack stack) {
        Item dropped = player.getWorld().dropItem(player.getLocation(), stack);
        dropped.setPickupDelay(200);
        dropped.setThrower(player.getUniqueId());
    }
}
