package org.natth.octopuspartys.spigot.api;

import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.util.UUID;

public class OctopusPartysAPI {

    private final OctopusPartysSpigot plugin;

    public OctopusPartysAPI(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
    }

    /**
     * Comprueba si el jugador está en una party.
     * En un entorno Bungee, esto requeriría consultar el caché o enviar un mensaje.
     * Por ahora, provee un método estático que los otros plugins puedan llamar.
     */
    public boolean isInParty(UUID playerUUID) {
        return false; // To be implemented with PartyManager sync
    }

    /**
     * Comprueba si los jugadores son amigos.
     */
    public boolean areFriends(UUID player1, UUID player2) {
        return plugin.getFriendsManager().areFriends(player1, player2);
    }

    /**
     * Devuelve la cantidad de amigos de un jugador.
     */
    public int getFriendCount(UUID playerUUID) {
        return plugin.getFriendsManager().getFriendCount(playerUUID);
    }
}
