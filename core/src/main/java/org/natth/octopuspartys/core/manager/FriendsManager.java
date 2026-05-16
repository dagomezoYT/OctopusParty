package org.natth.octopuspartys.core.manager;

import org.natth.octopuspartys.core.database.PlayerRepository;
import org.natth.octopuspartys.core.model.PlayerSettings;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FriendsManager {

    private final PlayerRepository playerRepository;
    // Map of Player UUID -> Settings
    private final Map<UUID, PlayerSettings> settingsCache = new ConcurrentHashMap<>();
    // Map of Player UUID -> Set of Friend UUIDs
    private final Map<UUID, Set<UUID>> friendsCache = new ConcurrentHashMap<>();
    // Pending requests: Target UUID -> Set of Requester UUIDs
    private final Map<UUID, Set<UUID>> pendingRequests = new ConcurrentHashMap<>();

    public FriendsManager(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public void loadPlayer(UUID uuid, PlayerSettings settings) {
        settingsCache.put(uuid, settings);
        friendsCache.put(uuid, new HashSet<>(playerRepository.getFriends(uuid)));
        pendingRequests.putIfAbsent(uuid, ConcurrentHashMap.newKeySet());
    }

    public void unloadPlayer(UUID uuid) {
        settingsCache.remove(uuid);
        friendsCache.remove(uuid);
        pendingRequests.remove(uuid);
    }

    public PlayerSettings getSettings(UUID uuid) {
        return settingsCache.get(uuid);
    }

    public boolean areFriends(UUID player1, UUID player2) {
        Set<UUID> list = friendsCache.get(player1);
        if (list != null) {
            return list.contains(player2);
        }
        return playerRepository.areFriends(player1, player2);
    }

    public void sendRequest(UUID from, UUID to) {
        pendingRequests.computeIfAbsent(to, k -> ConcurrentHashMap.newKeySet()).add(from);
    }

    public boolean hasRequest(UUID from, UUID to) {
        Set<UUID> requests = pendingRequests.get(to);
        return requests != null && requests.contains(from);
    }

    public void acceptRequest(UUID target, UUID requester) {
        Set<UUID> requests = pendingRequests.get(target);
        if (requests != null) {
            requests.remove(requester);
        }
        playerRepository.addFriend(target, requester);

        if (friendsCache.containsKey(target)) {
            friendsCache.get(target).add(requester);
        }
        if (friendsCache.containsKey(requester)) {
            friendsCache.get(requester).add(target);
        }
    }

    public void denyRequest(UUID target, UUID requester) {
        Set<UUID> requests = pendingRequests.get(target);
        if (requests != null) {
            requests.remove(requester);
        }
    }

    public void removeFriend(UUID player1, UUID player2) {
        playerRepository.removeFriend(player1, player2);
        if (friendsCache.containsKey(player1)) {
            friendsCache.get(player1).remove(player2);
        }
        if (friendsCache.containsKey(player2)) {
            friendsCache.get(player2).remove(player1);
        }
    }

    public Set<UUID> getFriends(UUID player) {
        return friendsCache.getOrDefault(player, Collections.emptySet());
    }
}
