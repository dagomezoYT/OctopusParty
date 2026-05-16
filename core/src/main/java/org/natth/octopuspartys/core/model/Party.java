package org.natth.octopuspartys.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Party {

    private final UUID leader;
    private final List<UUID> members;
    private String serverName; // Current server where the leader is located

    public Party(UUID leader, String serverName) {
        this.leader = leader;
        this.serverName = serverName;
        this.members = new ArrayList<>();
        this.members.add(leader);
    }

    public UUID getLeader() {
        return leader;
    }

    public List<UUID> getMembers() {
        return members;
    }

    public void addMember(UUID member) {
        if (!members.contains(member)) {
            members.add(member);
        }
    }

    public void removeMember(UUID member) {
        members.remove(member);
    }

    public boolean isMember(UUID player) {
        return members.contains(player);
    }

    public String getServerName() {
        return serverName;
    }

    public void setCurrentServer(String serverName) {
        this.serverName = serverName;
    }
}
