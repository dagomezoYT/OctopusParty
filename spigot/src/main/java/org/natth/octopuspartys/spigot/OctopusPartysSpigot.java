package org.natth.octopuspartys.spigot;

import org.bukkit.plugin.java.JavaPlugin;
import org.natth.octopuspartys.spigot.commands.FriendCommand;
import org.natth.octopuspartys.spigot.commands.PartyCommand;
import org.natth.octopuspartys.spigot.messaging.BungeeChannelListener;
import org.natth.octopuspartys.spigot.api.OctopusPartysAPI;
import org.natth.octopuspartys.spigot.utils.MenuConfig;
import org.natth.octopuspartys.spigot.database.MySQLDatabase;
import org.natth.octopuspartys.spigot.database.IDatabase;
import org.natth.octopuspartys.spigot.manager.FriendsManager;
import org.natth.octopuspartys.spigot.manager.LocalPartyManager;

public class OctopusPartysSpigot extends JavaPlugin {

    private BungeeChannelListener bungeeChannelListener;
    private boolean isProxyMode;
    private MenuConfig menuConfig;
    private OctopusPartysAPI api;
    private IDatabase database;
    private FriendsManager friendsManager;
    private LocalPartyManager localPartyManager;

    public boolean isProxyMode() {
        return isProxyMode;
    }

    public MenuConfig getMenus() {
        return menuConfig;
    }

    public OctopusPartysAPI getApi() {
        return api;
    }

    public IDatabase getStorage() {
        return database;
    }

    public FriendsManager getFriendsManager() {
        return friendsManager;
    }

    public LocalPartyManager getLocalPartyManager() {
        return localPartyManager;
    }

    @Override
    public void onEnable() {
        // Configuración
        getConfig().options().copyDefaults(true);
        saveDefaultConfig();

        if (getConfig().getBoolean("is-proxy-network", false)) {
            // Usa MySQL si estamos en modo Proxy
            this.database = new org.natth.octopuspartys.spigot.database.MySQLDatabase(this);
            if (!this.database.connect()) {
                getLogger().severe("===========================================");
                getLogger().severe("¡Fallo conexión MySQL! Usando YAML...");
                getLogger().severe("===========================================");
                this.database = new org.natth.octopuspartys.spigot.database.YamlDatabase(this);
                this.database.connect();
            } else {
                getLogger().info("Conectado a MySQL.");
            }
        } else {
            // Standalone modo, usa archivos YAML para evitar SQL errors en Spivots locales
            // aislados.
            getLogger().info("Modo local activado. Cargando datos de amigos en YAML...");
            this.database = new org.natth.octopuspartys.spigot.database.YamlDatabase(this);
            this.database.connect();
        }

        this.friendsManager = new FriendsManager(this);
        this.api = new OctopusPartysAPI(this);
        this.isProxyMode = getConfig().getBoolean("is-proxy-network", false);
        this.menuConfig = new MenuConfig(this);
        this.localPartyManager = new LocalPartyManager(this);

        // Register Channels only if Proxy mode is enabled
        this.bungeeChannelListener = new BungeeChannelListener(this);
        if (isProxyMode) {
            getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
            getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", bungeeChannelListener);
            getLogger().info("OctopusPartys running in PROXY mode (Bungee/Velocity sync enabled).");
        } else {
            getLogger().info("OctopusPartys running in STANDALONE mode (No proxy sync).");
        }

        // Register Commands
        getCommand("friend").setExecutor(new FriendCommand(this, bungeeChannelListener));
        getCommand("party").setExecutor(new PartyCommand(this, bungeeChannelListener));

        // Register Listeners
        getServer().getPluginManager().registerEvents(new org.natth.octopuspartys.spigot.listeners.PlayerListener(this),
                this);

        getLogger().info("OctopusPartys Spigot enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("OctopusPartys Spigot disabled!");
    }
}
