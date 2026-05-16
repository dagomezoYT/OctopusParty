package org.natth.octopuspartys.spigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;
import org.natth.octopuspartys.spigot.messaging.BungeeChannelListener;
import org.natth.octopuspartys.spigot.utils.ColorUtil;

public class FriendCommand implements CommandExecutor {

    private final OctopusPartysSpigot plugin;
    private final BungeeChannelListener bungeeChannel;

    public FriendCommand(OctopusPartysSpigot plugin, BungeeChannelListener bungeeChannel) {
        this.plugin = plugin;
        this.bungeeChannel = bungeeChannel;
    }

    private int getFriendLimit(Player player) {
        if (player.hasPermission("octopuspartys.friends.limit.unlimited"))
            return Integer.MAX_VALUE;
        if (player.hasPermission("octopuspartys.friends.limit.50"))
            return 50;
        if (player.hasPermission("octopuspartys.friends.limit.25"))
            return 25;
        if (player.hasPermission("octopuspartys.friends.limit.20"))
            return 20;
        if (player.hasPermission("octopuspartys.friends.limit.15"))
            return 15;
        if (player.hasPermission("octopuspartys.friends.limit.10"))
            return 10;
        return 5;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cEste comando es solo para jugadores.");
            return true;
        }

        Player player = (Player) sender;

        // Sin argumentos -> mostrar ayuda
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "menu":
            case "gui":
                new org.natth.octopuspartys.spigot.menus.FriendsMenu(plugin).open(player);
                break;

            case "help":
                sendHelp(player);
                break;

            case "add":
                if (args.length < 2) {
                    player.sendMessage("§cUso: /friend add <jugador>");
                    break;
                }
                int currentFriends = plugin.getApi().getFriendCount(player.getUniqueId());
                int limit = getFriendLimit(player);
                if (currentFriends >= limit) {
                    player.sendMessage(
                            "§c¡Has alcanzado tu límite de " + limit + " amigos! Compra un rango para añadir más.");
                    break;
                }
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "FRIEND_ADD", args[1]);
                    player.sendMessage("§aSolicitud de amistad enviada a §f" + args[1] + "§a.");
                } else {
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target != null) {
                        plugin.getFriendsManager().addFriendRequest(player.getUniqueId(), target.getUniqueId());

                        net.md_5.bungee.api.chat.TextComponent msg = new net.md_5.bungee.api.chat.TextComponent(
                                "§e¡" + player.getName() + " quiere ser tu amigo! ");
                        net.md_5.bungee.api.chat.TextComponent acceptBtn = new net.md_5.bungee.api.chat.TextComponent(
                                "§a[ACEPTAR]");
                        acceptBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND,
                                "/friend accept " + player.getName()));
                        net.md_5.bungee.api.chat.TextComponent denyBtn = new net.md_5.bungee.api.chat.TextComponent(
                                " §c[DENEGAR]");
                        denyBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND,
                                "/friend deny " + player.getName()));
                        msg.addExtra(acceptBtn);
                        msg.addExtra(denyBtn);
                        target.spigot().sendMessage(msg);
                        player.sendMessage("§aSolicitud de amistad enviada a §f" + args[1] + "§a.");
                    } else {
                        player.sendMessage("§c¡Jugador no encontrado o desconectado!");
                    }
                }
                break;

            case "accept":
                if (args.length < 2) {
                    player.sendMessage("§cUso: /friend accept <jugador>");
                    break;
                }
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "FRIEND_ACCEPT", args[1]);
                } else {
                    org.bukkit.OfflinePlayer requester = Bukkit.getOfflinePlayer(args[1]);
                    if (requester != null && plugin.getFriendsManager().hasFriendRequest(
                            player.getUniqueId(), requester.getUniqueId())) {
                        plugin.getFriendsManager().addFriend(player.getUniqueId(), requester.getUniqueId());
                        plugin.getFriendsManager().removeFriendRequest(player.getUniqueId(), requester.getUniqueId());
                        player.sendMessage("§a¡Tú y §f" + args[1] + " §ahora son amigos!");
                        if (requester.isOnline()) {
                            requester.getPlayer().sendMessage("§a¡Tú y §f" + player.getName() + " §aahora son amigos!");
                        }
                    } else {
                        player.sendMessage("§cNo tienes ninguna solicitud pendiente de §f" + args[1] + "§c.");
                    }
                }
                break;

            case "deny":
                if (args.length < 2) {
                    player.sendMessage("§cUso: /friend deny <jugador>");
                    break;
                }
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "FRIEND_DENY", args[1]);
                } else {
                    org.bukkit.OfflinePlayer req = Bukkit.getOfflinePlayer(args[1]);
                    if (req != null) {
                        plugin.getFriendsManager().removeFriendRequest(player.getUniqueId(), req.getUniqueId());
                        player.sendMessage("§cRechazaste la solicitud de §f" + args[1] + "§c.");
                    }
                }
                break;

            case "remove":
            case "delete":
                if (args.length < 2) {
                    player.sendMessage("§cUso: /friend remove <jugador>");
                    break;
                }
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "FRIEND_REMOVE", args[1]);
                } else {
                    org.bukkit.OfflinePlayer ft = Bukkit.getOfflinePlayer(args[1]);
                    if (ft != null)
                        plugin.getFriendsManager().removeFriend(player.getUniqueId(), ft.getUniqueId());
                }
                player.sendMessage("§cEliminaste a §f" + args[1] + " §cde tus amigos.");
                break;

            case "list":
                if (plugin.isProxyMode()) {
                    bungeeChannel.sendToBungee(player, "FRIEND_LIST");
                } else {
                    java.util.List<java.util.UUID> friends = plugin.getFriendsManager()
                            .getFriends(player.getUniqueId());
                    if (friends.isEmpty()) {
                        player.sendMessage(
                                ColorUtil.format("§7No tienes amigos todavía. Usa §f/friend add <jugador>§7."));
                    } else {
                        player.sendMessage(ColorUtil.format("§8═══ §b§lMis Amigos §8═══ §7(" + friends.size() + "/"
                                + getFriendLimit(player) + ")"));
                        for (java.util.UUID uid : friends) {
                            org.bukkit.OfflinePlayer fp = Bukkit.getOfflinePlayer(uid);
                            String name = fp.getName() != null ? fp.getName() : uid.toString();
                            String dot = fp.isOnline() ? "§a●" : "§c●";
                            player.sendMessage("  " + dot + " §f" + name);
                        }
                        player.sendMessage(ColorUtil.format("§8═══════════════════"));
                    }
                }
                break;

            case "toggle":
                if (plugin.isProxyMode())
                    bungeeChannel.sendToBungee(player, "FRIEND_TOGGLE");
                else
                    player.sendMessage("§eEl toggle de solicitudes solo está disponible en modo proxy.");
                break;

            default:
                player.sendMessage("§cSubcomando desconocido. Usa §e/friend help §cpara ver la ayuda.");
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§8════════ §b§lAmigos §8════════");
        player.sendMessage("§e/friends menu §7» Abrir el menú GUI de amigos");
        player.sendMessage("§e/friends add §b<jugador> §7» Enviar solicitud de amistad");
        player.sendMessage("§e/friends accept §b<jugador> §7» Aceptar solicitud");
        player.sendMessage("§e/friends deny §b<jugador> §7» Rechazar solicitud");
        player.sendMessage("§e/friends remove §b<jugador> §7» Eliminar un amigo");
        player.sendMessage("§e/friends list §7» Listar tus amigos con estado");
        player.sendMessage("§e/friends toggle §7» Activar/desactivar solicitudes");
        player.sendMessage("§8── §7Alias: §e/f menu, /f add, /f list§7, etc.");
        player.sendMessage("§8═════════════════════════");
    }
}
