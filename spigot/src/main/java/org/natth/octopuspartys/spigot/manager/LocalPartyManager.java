package org.natth.octopuspartys.spigot.manager;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.natth.octopuspartys.core.manager.PartyManager;
import org.natth.octopuspartys.core.model.Party;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.util.UUID;

public class LocalPartyManager {

    private final OctopusPartysSpigot plugin;
    private final PartyManager partyManager;

    public LocalPartyManager(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        this.partyManager = new PartyManager();
    }

    public void handleAction(Player player, String action, String... args) {
        switch (action) {
            case "PARTY_CREATE": {
                if (partyManager.getPartyByMember(player.getUniqueId()) != null) {
                    player.sendMessage("§cYa estás en una party. Sal primero con §e/party leave§c.");
                    return;
                }
                partyManager.createParty(player.getUniqueId(), "local");
                player.sendMessage("§a¡Party creada! Invita amigos con §e/party invite <jugador>§a.");
                break;
            }

            case "PARTY_INVITE": {
                if (args.length < 1)
                    return;
                String targetName = args[0];
                Player target = Bukkit.getPlayer(targetName);
                if (target == null) {
                    player.sendMessage("§c¡Jugador §f" + targetName + " §cno encontrado o desconectado!");
                    return;
                }
                Party party = partyManager.getPartyByMember(player.getUniqueId());
                if (party == null) {
                    partyManager.createParty(player.getUniqueId(), "local");
                    party = partyManager.getPartyByMember(player.getUniqueId());
                    player.sendMessage("§a¡Party creada automáticamente!");
                }
                partyManager.invitePlayer(player.getUniqueId(), target.getUniqueId());

                TextComponent msg = new TextComponent("§e¡" + player.getName() + " te invitó a su party! ");
                TextComponent accept = new TextComponent("§a[ACEPTAR]");
                accept.setClickEvent(
                        new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party accept " + player.getName()));
                accept.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new ComponentBuilder("§aHaz clic para aceptar").create()));
                TextComponent deny = new TextComponent(" §c[DENEGAR]");
                deny.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party deny " + player.getName()));
                deny.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new ComponentBuilder("§cHaz clic para rechazar").create()));
                msg.addExtra(accept);
                msg.addExtra(deny);
                target.spigot().sendMessage(msg);
                player.sendMessage("§aInvitación enviada a §f" + targetName + "§a.");
                break;
            }

            case "PARTY_ACCEPT": {
                if (args.length < 1)
                    return;
                String leaderName = args[0];
                Player leader = Bukkit.getPlayer(leaderName);
                if (leader == null) {
                    player.sendMessage("§c¡El jugador §f" + leaderName + " §cya no está conectado!");
                    return;
                }
                if (!partyManager.hasInvite(player.getUniqueId(), leader.getUniqueId())) {
                    player.sendMessage("§cNo tienes invitación pendiente de §f" + leaderName + "§c.");
                    return;
                }
                if (partyManager.joinParty(player.getUniqueId(), leader.getUniqueId())) {
                    player.sendMessage("§a¡Te uniste a la party de §f" + leaderName + "§a!");
                    Party p = partyManager.getParty(leader.getUniqueId());
                    if (p != null) {
                        for (UUID member : p.getMembers()) {
                            if (!member.equals(player.getUniqueId())) {
                                Player m = Bukkit.getPlayer(member);
                                if (m != null)
                                    m.sendMessage("§a" + player.getName() + " se unió a la party.");
                            }
                        }
                    }
                }
                break;
            }

            case "PARTY_LEAVE": {
                Party p = partyManager.getPartyByMember(player.getUniqueId());
                if (p == null) {
                    player.sendMessage("§cNo estás en ninguna party.");
                    return;
                }
                partyManager.leaveParty(player.getUniqueId());
                player.sendMessage("§cHas abandonado la party.");
                for (UUID member : p.getMembers()) {
                    if (!member.equals(player.getUniqueId())) {
                        Player m = Bukkit.getPlayer(member);
                        if (m != null)
                            m.sendMessage("§c" + player.getName() + " abandonó la party.");
                    }
                }
                break;
            }

            case "PARTY_DENY": {
                partyManager.leaveParty(player.getUniqueId());
                player.sendMessage("§cRechazaste la invitación.");
                break;
            }

            case "PARTY_KICK": {
                if (args.length < 1)
                    return;
                String targetName = args[0];
                Player target = Bukkit.getPlayer(targetName);
                if (target == null) {
                    player.sendMessage("§c¡Jugador §f" + targetName + " §cno encontrado!");
                    return;
                }
                Party party = partyManager.getPartyByMember(player.getUniqueId());
                if (party == null || !party.getLeader().equals(player.getUniqueId())) {
                    player.sendMessage("§cSolo el líder puede expulsar jugadores.");
                    return;
                }
                partyManager.kickPlayer(player.getUniqueId(), target.getUniqueId());
                target.sendMessage("§cFuiste expulsado de la party.");
                player.sendMessage("§aExpulsaste a §f" + targetName + " §ade la party.");
                break;
            }

            case "PARTY_DISBAND": {
                Party party = partyManager.getPartyByMember(player.getUniqueId());
                if (party == null || !party.getLeader().equals(player.getUniqueId())) {
                    player.sendMessage("§cNo eres el líder de ninguna party.");
                    return;
                }
                for (UUID member : party.getMembers()) {
                    Player m = Bukkit.getPlayer(member);
                    if (m != null)
                        m.sendMessage("§cLa party fue disuelta por el líder.");
                }
                partyManager.removeParty(player.getUniqueId());
                break;
            }

            case "PARTY_LIST": {
                Party p = partyManager.getPartyByMember(player.getUniqueId());
                if (p == null) {
                    player.sendMessage("§cNo estás en ninguna party.");
                    return;
                }
                player.sendMessage("§8═══ §6§lTu Party §8═══");
                for (UUID uid : p.getMembers()) {
                    Player m = Bukkit.getPlayer(uid);
                    String name = m != null ? m.getName() : uid.toString();
                    String dot = m != null ? "§a●" : "§c●";
                    String leader = uid.equals(p.getLeader()) ? " §6(Líder)" : "";
                    player.sendMessage("  " + dot + " §f" + name + leader);
                }
                player.sendMessage("§8═══════════════════");
                break;
            }

            case "PARTY_CHAT": {
                if (args.length < 1)
                    return;
                String message = args[0];
                Party p = partyManager.getPartyByMember(player.getUniqueId());
                if (p == null) {
                    player.sendMessage("§cNo estás en ninguna party.");
                    return;
                }
                String formatted = "§b[Party] §f" + player.getName() + ": §7" + message;
                for (UUID uid : p.getMembers()) {
                    Player m = Bukkit.getPlayer(uid);
                    if (m != null)
                        m.sendMessage(formatted);
                }
                break;
            }
        }
    }
}
