package org.natth.octopuspartys.spigot.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

public class BungeeChannelListener implements PluginMessageListener {

    private final OctopusPartysSpigot plugin;

    public BungeeChannelListener(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("BungeeCord")) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String subchannel = in.readUTF();

        if (subchannel.equals("OctopusPartys")) {
            short len = in.readShort();
            byte[] msgbytes = new byte[len];
            in.readFully(msgbytes);
            ByteArrayDataInput data = ByteStreams.newDataInput(msgbytes);

            String action = data.readUTF();
            handleAction(player, action, data);
        }
    }

    private void handleAction(Player player, String action, ByteArrayDataInput data) {
        if (action.equals("PARTY_INVITE_RECEIVED")) {
            String inviter = data.readUTF();

            TextComponent msg = new TextComponent("§e" + inviter + " invited you to their party! ");
            TextComponent acceptBtn = new TextComponent("§a[ACCEPT]");
            acceptBtn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party accept " + inviter));
            acceptBtn.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder("§aClick to accept").create()));

            TextComponent denyBtn = new TextComponent(" §c[DENY]");
            denyBtn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party leave"));
            denyBtn.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder("§cClick to deny").create()));

            msg.addExtra(acceptBtn);
            msg.addExtra(denyBtn);

            player.spigot().sendMessage(msg);

        } else if (action.equals("PARTY_LIST_RECEIVED")) {
            String membersList = data.readUTF();
            player.sendMessage("§8=================================");
            player.sendMessage("                 §b§lTU PARTY");
            player.sendMessage("§f" + membersList);
            player.sendMessage("§8=================================");

        } else if (action.equals("FRIEND_REQUEST_RECEIVED")) {
            String requester = data.readUTF();

            TextComponent msg = new TextComponent("§e" + requester + " wants to be your friend! ");
            TextComponent acceptBtn = new TextComponent("§a[ACCEPT]");
            acceptBtn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/friend accept " + requester));
            acceptBtn.setHoverEvent(
                    new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§aAccept friend").create()));

            msg.addExtra(acceptBtn);
            player.spigot().sendMessage(msg);
        }
    }

    public void sendToBungee(Player player, String action, String... args) {
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("OctopusPartys");

        ByteArrayDataOutput msgbytes = ByteStreams.newDataOutput();
        msgbytes.writeUTF(action);
        msgbytes.writeUTF(player.getName());
        msgbytes.writeUTF(player.getUniqueId().toString());
        for (String arg : args) {
            msgbytes.writeUTF(arg);
        }

        out.writeShort(msgbytes.toByteArray().length);
        out.write(msgbytes.toByteArray());

        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }
}
