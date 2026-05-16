package org.natth.octopuspartys.core.manager;

import org.natth.octopuspartys.core.model.Party;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class PartyManager {

    // Party Leader UUID -> Party object
    private final Map<UUID, Party> parties = new ConcurrentHashMap<>();

    // "targetUUID:inviterUUID" -> Boolean (Expires in 2 minutes)
    private final Cache<String, Boolean> invites = CacheBuilder.newBuilder()
            .expireAfterWrite(2, TimeUnit.MINUTES)
            .build();

    // Member UUID -> Leader UUID
    private final Map<UUID, UUID> playerPartyMap = new ConcurrentHashMap<>();

    public Party createParty(UUID leader, String serverName) {
        if (hasParty(leader))
            return null;

        Party party = new Party(leader, serverName);
        parties.put(leader, party);
        playerPartyMap.put(leader, leader);
        return party;
    }

    public void removeParty(UUID leader) {
        Party party = parties.remove(leader);
        if (party != null) {
            for (UUID member : party.getMembers()) {
                playerPartyMap.remove(member);
            }
        }
    }

    public Party getParty(UUID leader) {
        return parties.get(leader);
    }

    public Party getPartyByMember(UUID member) {
        UUID leader = playerPartyMap.get(member);
        return leader != null ? getParty(leader) : null;
    }

    public boolean hasParty(UUID player) {
        return playerPartyMap.containsKey(player);
    }

    public void invitePlayer(UUID inviter, UUID target) {
        invites.put(target.toString() + ":" + inviter.toString(), true);
    }

    public boolean hasInvite(UUID target, UUID inviter) {
        return invites.getIfPresent(target.toString() + ":" + inviter.toString()) != null;
    }

    public boolean joinParty(UUID player, UUID leader) {
        Party party = getParty(leader);
        if (party == null || hasParty(player))
            return false;

        party.addMember(player);
        playerPartyMap.put(player, leader);

        invites.invalidate(player.toString() + ":" + leader.toString());
        return true;
    }

    public void leaveParty(UUID player) {
        Party party = getPartyByMember(player);
        if (party != null) {
            party.removeMember(player);
            playerPartyMap.remove(player);

            if (party.getLeader().equals(player)) {
                // If leader leaves, disband for now. We can assign a new leader later.
                removeParty(player);
            }
        }
    }

    public void kickPlayer(UUID leader, UUID target) {
        Party party = getParty(leader);
        if (party != null && party.isMember(target)) {
            party.removeMember(target);
            playerPartyMap.remove(target);
        }
    }
}
