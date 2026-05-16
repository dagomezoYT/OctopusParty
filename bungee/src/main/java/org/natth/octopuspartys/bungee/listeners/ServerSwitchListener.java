package org.natth.octopuspartys.bungee.listeners;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.natth.octopuspartys.bungee.OctopusPartysBungee;
import org.natth.octopuspartys.core.model.Party;

import java.util.UUID;

public class ServerSwitchListener implements Listener {

    private final OctopusPartysBungee plugin;

    public ServerSwitchListener(OctopusPartysBungee plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerSwitch(ServerSwitchEvent event) {
        ProxiedPlayer player = event.getPlayer();
        Party party = plugin.getPartyManager().getParty(player.getUniqueId());

        // If the player is a leader of a party
        if (party != null) {
            String serverName = player.getServer().getInfo().getName();
            party.setCurrentServer(serverName);

            // Pull all members to the new server
            for (UUID memberUuid : party.getMembers()) {
                if (memberUuid.equals(player.getUniqueId()))
                    continue;

                ProxiedPlayer member = ProxyServer.getInstance().getPlayer(memberUuid);
                if (member != null && member.getServer() != null) {
                    if (!member.getServer().getInfo().getName().equals(serverName)) {
                        member.connect(player.getServer().getInfo());
                        member.sendMessage(net.md_5.bungee.api.chat.TextComponent
                                .fromLegacyText("§dYour party leader moved to §f" + serverName + "§d. Following..."));
                    }
                }
            }
        }
    }
}
