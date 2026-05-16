package org.natth.octopuspartys.spigot.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

public class PlayerListener implements Listener {

    private final OctopusPartysSpigot plugin;

    public PlayerListener(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getFriendsManager().loadPlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getFriendsManager().unloadPlayer(event.getPlayer().getUniqueId());
    }
}
