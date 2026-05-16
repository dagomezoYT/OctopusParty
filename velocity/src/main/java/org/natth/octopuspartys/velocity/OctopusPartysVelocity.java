package org.natth.octopuspartys.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.natth.octopuspartys.core.manager.PartyManager;
import org.natth.octopuspartys.velocity.listeners.ServerPostConnectListener;
import org.natth.octopuspartys.velocity.messaging.SpigotChannelListener;
import org.slf4j.Logger;

@Plugin(id = "octopuspartys", name = "OctopusPartys", version = "1.0-SNAPSHOT", description = "Partys and Friends system cross-server compatible", authors = {
        "natth" })
public class OctopusPartysVelocity {

    private final ProxyServer server;
    private final Logger logger;
    private SpigotChannelListener channelListener;
    private PartyManager partyManager;

    @Inject
    public OctopusPartysVelocity(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    public PartyManager getPartyManager() {
        return partyManager;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("OctopusPartys Velocity enabled!");

        this.partyManager = new PartyManager();

        // Register BungeeCord channel wrapper in velocity for Spigot Bungee channels
        server.getChannelRegistrar().register(SpigotChannelListener.BUNGEE_CHANNEL);

        channelListener = new SpigotChannelListener(this, server, partyManager);
        server.getEventManager().register(this, channelListener);
        server.getEventManager().register(this, new ServerPostConnectListener(this, server));
    }
}
