package org.natth.octopuspartys.velocity.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import org.natth.octopuspartys.velocity.OctopusPartysVelocity;

import org.natth.octopuspartys.core.manager.PartyManager;
import org.natth.octopuspartys.core.model.Party;

import java.util.Optional;
import java.util.UUID;

public class SpigotChannelListener {

    private final OctopusPartysVelocity plugin;
    private final ProxyServer proxy;
    private final PartyManager partyManager;
    public static final MinecraftChannelIdentifier BUNGEE_CHANNEL = MinecraftChannelIdentifier.from("bungeecord:main");

    public SpigotChannelListener(OctopusPartysVelocity plugin, ProxyServer proxy, PartyManager partyManager) {
        this.plugin = plugin;
        this.proxy = proxy;
        this.partyManager = partyManager;
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getIdentifier().equals(BUNGEE_CHANNEL)) {
            // Also support legacy BungeeCord string if registered
            if (!event.getIdentifier().getId().equals("BungeeCord")) {
                return;
            }
        }

        if (!(event.getSource() instanceof ServerConnection)) {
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
            Optional<Player> playerOpt = proxy.getPlayer(playerUuid);

            if (!playerOpt.isPresent())
                return;
            Player player = playerOpt.get();

            handleAction(player, action, data);
        }
    }

    private void handleAction(Player player, String action, ByteArrayDataInput data) {
        if (action.equals("PARTY_CREATE")) {
            Optional<RegisteredServer> srv = player.getCurrentServer().map(conn -> conn.getServer());
            if (srv.isPresent()) {
                partyManager.createParty(player.getUniqueId(), srv.get().getServerInfo().getName());
            }
        } else if (action.equals("PARTY_INVITE")) {
            String targetName = data.readUTF();
            Optional<Player> targetOpt = proxy.getPlayer(targetName);

            if (targetOpt.isPresent()) {
                Player target = targetOpt.get();
                if (partyManager.getPartyByMember(player.getUniqueId()) == null) {
                    Optional<RegisteredServer> srv = player.getCurrentServer().map(conn -> conn.getServer());
                    if (srv.isPresent()) {
                        partyManager.createParty(player.getUniqueId(), srv.get().getServerInfo().getName());
                        player.sendMessage(Component.text("§a¡Party creada automáticamente!"));
                    }
                }
                partyManager.invitePlayer(player.getUniqueId(), target.getUniqueId());
                sendToSpigot(target, "PARTY_INVITE_RECEIVED", player.getUsername());
            }
        } else if (action.equals("PARTY_ACCEPT")) {
            String leaderName = data.readUTF();
            Optional<Player> leaderOpt = proxy.getPlayer(leaderName);
            if (leaderOpt.isPresent()) {
                Player leader = leaderOpt.get();
                if (partyManager.hasInvite(player.getUniqueId(), leader.getUniqueId())) {
                    if (partyManager.joinParty(player.getUniqueId(), leader.getUniqueId())) {
                        Optional<RegisteredServer> leaderServerOpt = leader.getCurrentServer()
                                .map(conn -> conn.getServer());
                        if (leaderServerOpt.isPresent()) {
                            player.createConnectionRequest(leaderServerOpt.get()).fireAndForget();
                        }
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
                    Optional<Player> memberOpt = proxy.getPlayer(u);
                    if (memberOpt.isPresent()) {
                        if (members.length() > 0)
                            members.append(", ");
                        members.append(memberOpt.get().getUsername());
                        if (u.equals(p.getLeader()))
                            members.append(" (Líder)");
                    }
                }
                sendToSpigot(player, "PARTY_LIST_RECEIVED", members.toString());
            } else {
                player.sendMessage(Component.text("§cNo estás en una party."));
            }
        } else if (action.equals("PARTY_CHAT")) {
            String msg = data.readUTF();
            Party p = partyManager.getPartyByMember(player.getUniqueId());
            if (p != null) {
                for (UUID u : p.getMembers()) {
                    Optional<Player> memberOpt = proxy.getPlayer(u);
                    if (memberOpt.isPresent()) {
                        memberOpt.get().sendMessage(Component.text("§b[Party] §f" + player.getUsername() + ": " + msg));
                    }
                }
            }
        } else if (action.equals("FRIEND_ADD")) {
            String targetName = data.readUTF();
            Optional<Player> targetOpt = proxy.getPlayer(targetName);

            if (targetOpt.isPresent()) {
                Player target = targetOpt.get();
                // TODO: Store friend request
                sendToSpigot(target, "FRIEND_REQUEST_RECEIVED", player.getUsername());
                player.sendMessage(Component.text("§aFriend request sent to " + targetName));
            } else {
                player.sendMessage(Component.text("§cPlayer not online, saving to DB..."));
            }
        }
    }

    public void sendToSpigot(Player player, String action, String... args) {
        Optional<ServerConnection> serverOpt = player.getCurrentServer();
        if (!serverOpt.isPresent())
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

        try {
            serverOpt.get().sendPluginMessage(BUNGEE_CHANNEL, out.toByteArray());
        } catch (Exception e) {
            // fallback for older servers that register "BungeeCord" legacy
            serverOpt.get().sendPluginMessage(MinecraftChannelIdentifier.from("bungeecord:main"), out.toByteArray());
        }
    }
}
