package org.natth.octopuspartys.spigot.database;

import java.util.List;
import java.util.UUID;

public interface IDatabase {
    boolean connect();

    List<UUID> getFriends(UUID player);

    void addFriend(UUID player, UUID friend);

    void removeFriend(UUID player, UUID friend);
}
