package org.natth.octopuspartys.spigot.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;
import org.natth.octopuspartys.spigot.messaging.BungeeChannelListener;

public class PartyCommand implements CommandExecutor {

    private final OctopusPartysSpigot plugin;
    private final BungeeChannelListener bungeeChannel;

    public PartyCommand(OctopusPartysSpigot plugin, BungeeChannelListener bungeeChannel) {
        this.plugin = plugin;
        this.bungeeChannel = bungeeChannel;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cEste comando es solo para jugadores.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "create":
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_CREATE");
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_CREATE");
                break;

            case "invite":
                if (args.length < 2) {
                    sendHelp(player);
                    break;
                }
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "PARTY_INVITE", args[1]);
                } else {
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_INVITE", args[1]);
                }
                break;

            case "accept":
                if (args.length < 2) {
                    sendHelp(player);
                    break;
                }
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_ACCEPT", args[1]);
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_ACCEPT", args[1]);
                break;

            case "deny":
            case "leave":
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, sub.equals("leave") ? "PARTY_LEAVE" : "PARTY_DENY",
                            args.length >= 2 ? args[1] : "");
                } else {
                    plugin.getLocalPartyManager().handleAction(player,
                            sub.equals("leave") ? "PARTY_LEAVE" : "PARTY_DENY");
                }
                break;

            case "kick":
                if (args.length < 2) {
                    sendHelp(player);
                    break;
                }
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_KICK", args[1]);
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_KICK", args[1]);
                break;

            case "list":
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_LIST");
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_LIST");
                break;

            case "disband":
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_DISBAND");
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_DISBAND");
                break;

            case "chat":
                if (args.length < 2) {
                    player.sendMessage("§cUso: /party chat <mensaje>");
                    break;
                }
                StringBuilder msg = new StringBuilder();
                for (int i = 1; i < args.length; i++)
                    msg.append(args[i]).append(" ");
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "PARTY_CHAT", msg.toString().trim());
                else
                    plugin.getLocalPartyManager().handleAction(player, "PARTY_CHAT", msg.toString().trim());
                break;

            case "help":
                sendHelp(player);
                break;

            default:
                player.sendMessage("§cSubcomando desconocido. Usa §e/party §cpara ver la ayuda.");
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§8════════ §6§lOctopusPartys §8════════");
        player.sendMessage("§e/party create §7» Crear una nueva party");
        player.sendMessage("§e/party invite §b<jugador> §7» Invitar a un jugador");
        player.sendMessage("§e/party accept §b<jugador> §7» Aceptar una invitación");
        player.sendMessage("§e/party deny §b<jugador> §7» Denegar una invitación");
        player.sendMessage("§e/party kick §b<jugador> §7» Expulsar a un miembro (líder)");
        player.sendMessage("§e/party leave §7» Salir de tu party");
        player.sendMessage("§e/party disband §7» Disolver la party (líder)");
        player.sendMessage("§e/party list §7» Ver los miembros de la party");
        player.sendMessage("§e/party chat §b<mensaje> §7» Enviar mensaje al chat de party");
        player.sendMessage("§e/p §b<mensaje> §7» Alias rápido para chat de party");
        player.sendMessage("§8════════════════════════════════");
    }
}
