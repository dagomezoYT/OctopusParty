package org.natth.octopuspartys.core.model;

import java.util.UUID;

public class PlayerSettings {

    private final UUID uuid;
    private boolean acceptFriendRequests;
    private boolean acceptPartyInvites;

    public PlayerSettings(UUID uuid, boolean acceptFriendRequests, boolean acceptPartyInvites) {
        this.uuid = uuid;
        this.acceptFriendRequests = acceptFriendRequests;
        this.acceptPartyInvites = acceptPartyInvites;
    }

    public UUID getUuid() {
        return uuid;
    }

    public boolean isAcceptFriendRequests() {
        return acceptFriendRequests;
    }

    public void setAcceptFriendRequests(boolean acceptFriendRequests) {
        this.acceptFriendRequests = acceptFriendRequests;
    }

    public boolean isAcceptPartyInvites() {
        return acceptPartyInvites;
    }

    public void setAcceptPartyInvites(boolean acceptPartyInvites) {
        this.acceptPartyInvites = acceptPartyInvites;
    }
}
