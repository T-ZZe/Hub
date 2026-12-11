package fr.hubcore;

import fr.hubcore.command.HubCommand;
import fr.hubcore.listener.HubProtectionListener;
import fr.hubcore.listener.JoinListener;
import fr.hubcore.listener.NpcListener;
import fr.hubcore.mode.ModeManager;
import fr.hubcore.npc.NpcManager;
import fr.hubcore.util.Messages;
import fr.hubcore.world.WorldManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Point d'entree du plugin. Cree les gestionnaires dans le bon ordre :
 * mondes -> modes -> PNJ -> commandes/listeners.
 */
public final class HubCore extends JavaPlugin {

    private WorldManager worldManager;
    private ModeManager modeManager;
    private NpcManager npcManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Messages.init(this);

        worldManager = new WorldManager(this);
        worldManager.loadHub();

        modeManager = new ModeManager(this);
        modeManager.loadWorlds();

        npcManager = new NpcManager(this);
        npcManager.start();

        worldManager.startMaintenance();

        HubCommand hubCommand = new HubCommand(this);
        PluginCommand command = getCommand("hub");
        if (command != null) {
            command.setExecutor(hubCommand);
            command.setTabCompleter(hubCommand);
        }

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new NpcListener(this), this);
        pm.registerEvents(new HubProtectionListener(this), this);
        pm.registerEvents(new JoinListener(this), this);

        getLogger().info("HubCore active : " + modeManager.ids().size() + " modes charges.");
    }

    public WorldManager worldManager() { return worldManager; }
    public ModeManager modeManager() { return modeManager; }
    public NpcManager npcManager() { return npcManager; }
}
