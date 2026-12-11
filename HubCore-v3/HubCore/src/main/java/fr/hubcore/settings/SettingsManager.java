package fr.hubcore.settings;

import fr.hubcore.HubCore;
import fr.hubcore.combat.CombatSanction;
import fr.hubcore.combat.LimitedItem;
import fr.hubcore.combat.RestrictedItem;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

/**
 * Reglages modifiables en jeu (/hardcore et /combat), sauvegardes dans settings.yml.
 * Les ecritures sont regroupees (1 sauvegarde max par seconde) pour eviter les ralentissements.
 */
public final class SettingsManager {

    public static final int DEFAULT_BAN_HOURS = 120; // 5 jours
    public static final int MIN_BAN_HOURS = 1;
    public static final int MAX_BAN_HOURS = 24 * 365;
    public static final int[] COMBAT_DURATIONS = {45, 30, 20, 15};
    public static final int MAX_LIMIT = 128;

    private final HubCore plugin;
    private final File file;
    private final YamlConfiguration yaml;
    private boolean savePending;

    public SettingsManager(HubCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "settings.yml");
        this.yaml = YamlConfiguration.loadConfiguration(file);
    }

    // ---------------------------------------------------------------- Hardcore

    public int banHours() {
        return Math.max(MIN_BAN_HOURS, Math.min(MAX_BAN_HOURS, yaml.getInt("hardcore.ban-hours", DEFAULT_BAN_HOURS)));
    }

    public void setBanHours(int hours) {
        yaml.set("hardcore.ban-hours", Math.max(MIN_BAN_HOURS, Math.min(MAX_BAN_HOURS, hours)));
        saveSoon();
    }

    // ---------------------------------------------------------------- Combat

    public boolean combatEnabled() { return yaml.getBoolean("combat.enabled", true); }

    public void setCombatEnabled(boolean value) {
        yaml.set("combat.enabled", value);
        saveSoon();
    }

    public int combatDuration() { return yaml.getInt("combat.duration-seconds", 30); }

    public void setCombatDuration(int seconds) {
        yaml.set("combat.duration-seconds", seconds);
        saveSoon();
    }

    public CombatSanction sanction() {
        try {
            return CombatSanction.valueOf(yaml.getString("combat.quit-sanction", "KILL"));
        } catch (IllegalArgumentException ex) {
            return CombatSanction.KILL;
        }
    }

    public void setSanction(CombatSanction sanction) {
        yaml.set("combat.quit-sanction", sanction.name());
        saveSoon();
    }

    // ---------------------------------------------------------------- Objets interdits

    public boolean itemBanned(RestrictedItem item) {
        return yaml.getBoolean("combat.banned-items." + item.key(), false);
    }

    public void setItemBanned(RestrictedItem item, boolean banned) {
        yaml.set("combat.banned-items." + item.key(), banned);
        saveSoon();
    }

    // ---------------------------------------------------------------- Limites d'inventaire

    public boolean limitEnabled(LimitedItem item) {
        return yaml.getBoolean("combat.limits." + item.key() + ".enabled", false);
    }

    public void setLimitEnabled(LimitedItem item, boolean enabled) {
        yaml.set("combat.limits." + item.key() + ".enabled", enabled);
        saveSoon();
    }

    public int limitMax(LimitedItem item) {
        return Math.max(0, Math.min(MAX_LIMIT, yaml.getInt("combat.limits." + item.key() + ".max", item.defaultMax())));
    }

    public void setLimitMax(LimitedItem item, int max) {
        yaml.set("combat.limits." + item.key() + ".max", Math.max(0, Math.min(MAX_LIMIT, max)));
        saveSoon();
    }

    public boolean anyLimitEnabled() {
        for (LimitedItem item : LimitedItem.values()) {
            if (limitEnabled(item)) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- Dimensions & entites

    public boolean netherEnabled() { return yaml.getBoolean("dimensions.nether", true); }

    public void setNetherEnabled(boolean value) {
        yaml.set("dimensions.nether", value);
        saveSoon();
    }

    public boolean endEnabled() { return yaml.getBoolean("dimensions.end", true); }

    public void setEndEnabled(boolean value) {
        yaml.set("dimensions.end", value);
        saveSoon();
    }

    public boolean blockForeignEntities() { return yaml.getBoolean("entities.block-foreign", true); }

    public void setBlockForeignEntities(boolean value) {
        yaml.set("entities.block-foreign", value);
        saveSoon();
    }

    // ---------------------------------------------------------------- Sauvegarde

    private void saveSoon() {
        if (savePending) return;
        savePending = true;
        Bukkit.getScheduler().runTaskLater(plugin, this::flush, 20L);
    }

    /** Ecrit le fichier immediatement (appele aussi a l'arret du serveur). */
    public void flush() {
        savePending = false;
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Impossible de sauvegarder settings.yml : " + ex.getMessage());
        }
    }
}
