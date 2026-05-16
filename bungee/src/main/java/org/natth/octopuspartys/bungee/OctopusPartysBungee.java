package org.natth.octopuspartys.bungee;

import net.md_5.bungee.api.plugin.Plugin;
import org.natth.octopuspartys.bungee.messaging.SpigotChannelListener;
import org.natth.octopuspartys.bungee.listeners.ServerSwitchListener;
import org.natth.octopuspartys.core.manager.PartyManager;

public class OctopusPartysBungee extends Plugin {

    private PartyManager partyManager;

    public PartyManager getPartyManager() {
        return partyManager;
    }

    @Override
    public void onEnable() {
        this.partyManager = new PartyManager();

        getProxy().registerChannel("BungeeCord");
        getProxy().getPluginManager().registerListener(this, new SpigotChannelListener(this, partyManager));
        getProxy().getPluginManager().registerListener(this, new ServerSwitchListener(this));

        getLogger().info("OctopusPartys Bungee enabled!");
    }

    @Override
    public void onDisable() {
        getProxy().unregisterChannel("BungeeCord");
        getLogger().info("OctopusPartys Bungee disabled!");
    }
}
