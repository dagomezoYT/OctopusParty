package org.natth.octopuspartys.spigot.manager;

import org.bukkit.Bukkit;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FriendsManager {

    private final OctopusPartysSpigot plugin;
    private final Map<UUID, List<UUID>> friendsCache;
    private final com.google.common.cache.Cache<String, Boolean> friendRequests;

    public FriendsManager(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        this.friendsCache = new ConcurrentHashMap<>();
        this.friendRequests = com.google.common.cache.CacheBuilder.newBuilder()
                .expireAfterWrite(5, java.util.concurrent.TimeUnit.MINUTES)
                .build();
    }

    public void addFriendRequest(UUID requester, UUID target) {
        friendRequests.put(target.toString() + ":" + requester.toString(), true);
    }

    public boolean hasFriendRequest(UUID target, UUID requester) {
        return friendRequests.getIfPresent(target.toString() + ":" + requester.toString()) != null;
    }

    public void removeFriendRequest(UUID target, UUID requester) {
        if (friendRequests.getIfPresent(target.toString() + ":" + requester.toString()) != null) {
            friendRequests.invalidate(target.toString() + ":" + requester.toString());
        }
    }

    public void loadPlayer(UUID uuid) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            List<UUID> friends = plugin.getStorage().getFriends(uuid);
            friendsCache.put(uuid, friends);
        });
    }

    public void unloadPlayer(UUID uuid) {
        friendsCache.remove(uuid);
    }

    public List<UUID> getFriends(UUID uuid) {
        return friendsCache.getOrDefault(uuid, new ArrayList<>());
    }

    public int getFriendCount(UUID uuid) {
        return getFriends(uuid).size();
    }

    public boolean areFriends(UUID p1, UUID p2) {
        List<UUID> p1Friends = getFriends(p1);
        if (p1Friends.contains(p2))
            return true;
        // In case they are loaded in p2's cache
        List<UUID> p2Friends = getFriends(p2);
        return p2Friends.contains(p1);
    }

    public void addFriend(UUID uuid, UUID friend) {
        List<UUID> list = getFriends(uuid);
        if (!list.contains(friend))
            list.add(friend);
        friendsCache.put(uuid, list);

        List<UUID> flist = getFriends(friend);
        if (!flist.contains(uuid))
            flist.add(uuid);
        friendsCache.put(friend, flist);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            plugin.getStorage().addFriend(uuid, friend);
            plugin.getStorage().addFriend(friend, uuid);
        });
    }

    public void removeFriend(UUID uuid, UUID friend) {
        List<UUID> list = getFriends(uuid);
        list.remove(friend);
        friendsCache.put(uuid, list);

        List<UUID> flist = getFriends(friend);
        flist.remove(uuid);
        friendsCache.put(friend, flist);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            plugin.getStorage().removeFriend(uuid, friend);
            plugin.getStorage().removeFriend(friend, uuid);
        });
    }
}
