package org.natth.octopuspartys.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import org.natth.octopuspartys.core.model.Party;
import org.natth.octopuspartys.velocity.OctopusPartysVelocity;

import java.util.Optional;
import java.util.UUID;

public class ServerPostConnectListener {

    private final OctopusPartysVelocity plugin;
    private final ProxyServer proxy;

    public ServerPostConnectListener(OctopusPartysVelocity plugin, ProxyServer proxy) {
        this.plugin = plugin;
        this.proxy = proxy;
    }

    @Subscribe
    public void onServerSwitch(ServerPostConnectEvent event) {
        Player player = event.getPlayer();
        Party party = plugin.getPartyManager().getParty(player.getUniqueId());

        if (party != null) {
            Optional<RegisteredServer> serverOpt = player.getCurrentServer().map(conn -> conn.getServer());
            if (serverOpt.isPresent()) {
                RegisteredServer targetServer = serverOpt.get();
                String serverName = targetServer.getServerInfo().getName();
                party.setCurrentServer(serverName);

                // Pull members
                for (UUID memberUuid : party.getMembers()) {
                    if (memberUuid.equals(player.getUniqueId()))
                        continue;

                    Optional<Player> memberOpt = proxy.getPlayer(memberUuid);
                    if (memberOpt.isPresent()) {
                        Player member = memberOpt.get();
                        Optional<RegisteredServer> currentServer = member.getCurrentServer()
                                .map(conn -> conn.getServer());

                        if (!currentServer.isPresent()
                                || !currentServer.get().getServerInfo().getName().equals(serverName)) {
                            member.createConnectionRequest(targetServer).fireAndForget();
                            member.sendMessage(Component
                                    .text("§dYour party leader moved to §f" + serverName + "§d. Following..."));
                        }
                    }
                }
            }
        }
    }
}
