package fr.hubcore;

import fr.hubcore.combat.CombatManager;
import fr.hubcore.combat.InventoryLimiter;
import fr.hubcore.command.CombatCommand;
import fr.hubcore.command.HardcoreCommand;
import fr.hubcore.command.HubCommand;
import fr.hubcore.hardcore.BanManager;
import fr.hubcore.listener.CombatListener;
import fr.hubcore.listener.CombatRestrictionListener;
import fr.hubcore.listener.DimensionListener;
import fr.hubcore.listener.GuiListener;
import fr.hubcore.listener.HardcoreListener;
import fr.hubcore.listener.HubProtectionListener;
import fr.hubcore.listener.HubTeleportListener;
import fr.hubcore.listener.JoinListener;
import fr.hubcore.listener.LimitListener;
import fr.hubcore.listener.NpcListener;
import fr.hubcore.listener.PositionListener;
import fr.hubcore.mode.ModeManager;
import fr.hubcore.mode.PositionManager;
import fr.hubcore.npc.NpcManager;
import fr.hubcore.settings.SettingsManager;
import fr.hubcore.teleport.HubTeleporter;
import fr.hubcore.util.Messages;
import fr.hubcore.world.WorldManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

/**
 * Point d'entree du plugin. Ordre de creation :
 * reglages -> mondes -> modes -> PNJ -> commandes/listeners.
 */
public final class HubCore extends JavaPlugin {

    /** Incrementer quand config.yml change : l'ancien fichier est sauvegarde en config.old.yml puis remplace. */
    private static final int CONFIG_VERSION = 3;

    private SettingsManager settingsManager;
    private WorldManager worldManager;
    private ModeManager modeManager;
    private NpcManager npcManager;
    private PositionManager positionManager;
    private CombatManager combatManager;
    private InventoryLimiter inventoryLimiter;
    private BanManager banManager;
    private HubTeleporter hubTeleporter;

    @Override
    public void onEnable() {
        setupConfig();
        Messages.init(this);

        settingsManager = new SettingsManager(this);
        banManager = new BanManager(this);

        worldManager = new WorldManager(this);
        worldManager.loadHub();

        positionManager = new PositionManager(this);
        combatManager = new CombatManager(this);
        inventoryLimiter = new InventoryLimiter(this);
        hubTeleporter = new HubTeleporter(this);

        modeManager = new ModeManager(this);
        modeManager.loadWorlds();

        npcManager = new NpcManager(this);
        npcManager.start();

        worldManager.startMaintenance();
        inventoryLimiter.start();

        HubCommand hubCommand = new HubCommand(this);
        register("hub", hubCommand, hubCommand);
        HardcoreCommand hardcoreCommand = new HardcoreCommand(this);
        register("hardcore", hardcoreCommand, hardcoreCommand);
        register("combat", new CombatCommand(this), null);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new GuiListener(), this);
        pm.registerEvents(new NpcListener(this), this);
        pm.registerEvents(new HubProtectionListener(this), this);
        pm.registerEvents(new JoinListener(this), this);
        pm.registerEvents(new PositionListener(this), this);
        pm.registerEvents(new HubTeleportListener(this), this);
        pm.registerEvents(new CombatListener(this), this);
        pm.registerEvents(new CombatRestrictionListener(this), this);
        pm.registerEvents(new LimitListener(this), this);
        pm.registerEvents(new HardcoreListener(this), this);
        pm.registerEvents(new DimensionListener(this), this);

        getLogger().info("HubCore active : " + modeManager.ids().size() + " modes charges.");
    }

    @Override
    public void onDisable() {
        if (settingsManager != null) {
            settingsManager.flush();
        }
    }

    private void register(String name, CommandExecutor executor, TabCompleter completer) {
        PluginCommand command = getCommand(name);
        if (command == null) return;
        command.setExecutor(executor);
        if (completer != null) command.setTabCompleter(completer);
    }

    /** Cree config.yml ; le remplace (avec sauvegarde) si c'est une ancienne version. */
    private void setupConfig() {
        saveDefaultConfig();
        if (getConfig().getInt("config-version", 0) < CONFIG_VERSION) {
            File file = new File(getDataFolder(), "config.yml");
            File backup = new File(getDataFolder(), "config.old.yml");
            if (backup.exists() && !backup.delete()) {
                getLogger().warning("Impossible de supprimer config.old.yml");
            }
            if (!file.renameTo(backup)) {
                getLogger().warning("Impossible de sauvegarder l'ancien config.yml");
            }
            saveDefaultConfig();
            reloadConfig();
            getLogger().warning("config.yml mis a jour (ancienne version : config.old.yml).");
        }
    }

    public SettingsManager settings() { return settingsManager; }
    public WorldManager worldManager() { return worldManager; }
    public ModeManager modeManager() { return modeManager; }
    public NpcManager npcManager() { return npcManager; }
    public PositionManager positions() { return positionManager; }
    public CombatManager combat() { return combatManager; }
    public InventoryLimiter limiter() { return inventoryLimiter; }
    public BanManager bans() { return banManager; }
    public HubTeleporter hubTeleporter() { return hubTeleporter; }
}
