package org.natth.octopuspartys.bungee.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.natth.octopuspartys.bungee.OctopusPartysBungee;

import org.natth.octopuspartys.core.manager.PartyManager;
import org.natth.octopuspartys.core.model.Party;

import java.util.UUID;

public class SpigotChannelListener implements Listener {

    private final OctopusPartysBungee plugin;
    private final PartyManager partyManager;

    public SpigotChannelListener(OctopusPartysBungee plugin, PartyManager partyManager) {
        this.plugin = plugin;
        this.partyManager = partyManager;
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getTag().equals("BungeeCord")) {
            return;
        }

        if (!(event.getSender() instanceof Server)) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(event.getData());
        String subchannel = in.readUTF();

        if (subchannel.equals("OctopusPartys")) {
            short len = in.readShort();
            byte[] msgbytes = new byte[len];
            in.readFully(msgbytes);
            ByteArrayDataInput data = ByteStreams.newDataInput(msgbytes);

            String action = data.readUTF();
            String playerName = data.readUTF();
            String playerUuidStr = data.readUTF();
            UUID playerUuid = UUID.fromString(playerUuidStr);
            ProxiedPlayer player = ProxyServer.getInstance().getPlayer(playerUuid);

            if (player == null)
                return;

            handleAction(player, action, data);
        }
    }

    private void handleAction(ProxiedPlayer player, String action, ByteArrayDataInput data) {
        if (action.equals("PARTY_CREATE")) {
            partyManager.createParty(player.getUniqueId(), player.getServer().getInfo().getName());
        } else if (action.equals("PARTY_INVITE")) {
            String targetName = data.readUTF();
            ProxiedPlayer target = ProxyServer.getInstance().getPlayer(targetName);

            if (target != null) {
                if (partyManager.getPartyByMember(player.getUniqueId()) == null) {
                    partyManager.createParty(player.getUniqueId(), player.getServer().getInfo().getName());
                    player.sendMessage(net.md_5.bungee.api.chat.TextComponent.fromLegacyText("§a¡Party creada automáticamente!"));
                }
                partyManager.invitePlayer(player.getUniqueId(), target.getUniqueId());
                sendToSpigot(target, "PARTY_INVITE_RECEIVED", player.getName());
            }
        } else if (action.equals("PARTY_ACCEPT")) {
            String leaderName = data.readUTF();
            ProxiedPlayer leader = ProxyServer.getInstance().getPlayer(leaderName);
            if (leader != null) {
                if (partyManager.hasInvite(player.getUniqueId(), leader.getUniqueId())) {
                    if (partyManager.joinParty(player.getUniqueId(), leader.getUniqueId())) {
                        player.connect(leader.getServer().getInfo());
                    }
                }
            }
        } else if (action.equals("PARTY_LEAVE")) {
            partyManager.leaveParty(player.getUniqueId());
        } else if (action.equals("PARTY_LIST")) {
            Party p = partyManager.getPartyByMember(player.getUniqueId());
            if (p != null) {
                StringBuilder members = new StringBuilder();
                for (UUID u : p.getMembers()) {
                    ProxiedPlayer member = ProxyServer.getInstance().getPlayer(u);
                    if (member != null) {
                        if (members.length() > 0)
                            members.append(", ");
                        members.append(member.getName());
                        if (u.equals(p.getLeader()))
                            members.append(" (Líder)");
                    }
                }
                sendToSpigot(player, "PARTY_LIST_RECEIVED", members.toString());
            } else {
                player.sendMessage(net.md_5.bungee.api.chat.TextComponent.fromLegacyText("§cNo estás en una party."));
            }
        } else if (action.equals("PARTY_CHAT")) {
            String msg = data.readUTF();
            Party p = partyManager.getPartyByMember(player.getUniqueId());
            if (p != null) {
                for (UUID u : p.getMembers()) {
                    ProxiedPlayer member = ProxyServer.getInstance().getPlayer(u);
                    if (member != null)
                        member.sendMessage(net.md_5.bungee.api.chat.TextComponent
                                .fromLegacyText("§b[Party] §f" + player.getName() + ": " + msg));
                }
            }
        } else if (action.equals("FRIEND_ADD")) {
            String targetName = data.readUTF();
            ProxiedPlayer target = ProxyServer.getInstance().getPlayer(targetName);
            if (target != null) {
                // TODO: Store friend request
                sendToSpigot(target, "FRIEND_REQUEST_RECEIVED", player.getName());
                player.sendMessage(net.md_5.bungee.api.chat.TextComponent
                        .fromLegacyText("§aFriend request sent to " + targetName));
            } else {
                player.sendMessage(net.md_5.bungee.api.chat.TextComponent.fromLegacyText(
                        "§cPlayer not online, but we'll try to save it to DB (not implemented here fully yet)."));
            }
        }
    }

    public void sendToSpigot(ProxiedPlayer player, String action, String... args) {
        if (player.getServer() == null)
            return;

        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("OctopusPartys");

        ByteArrayDataOutput msgbytes = ByteStreams.newDataOutput();
        msgbytes.writeUTF(action);
        for (String arg : args) {
            msgbytes.writeUTF(arg);
        }

        out.writeShort(msgbytes.toByteArray().length);
        out.write(msgbytes.toByteArray());

        player.getServer().getInfo().sendData("BungeeCord", out.toByteArray());
    }
}
