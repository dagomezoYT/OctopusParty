package org.natth.octopuspartys.core.database;

import org.natth.octopuspartys.core.model.PlayerSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Logger;

public class SettingsRepository {

    private final MySQLConnection mySQLConnection;
    private final Logger logger;

    public SettingsRepository(MySQLConnection mySQLConnection, Logger logger) {
        this.mySQLConnection = mySQLConnection;
        this.logger = logger;
    }

    public PlayerSettings getSettings(UUID uuid) {
        String query = "SELECT `accept_friend_requests`, `accept_party_invites` FROM `octopus_partys_settings` WHERE `uuid` = ?;";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PlayerSettings(
                            uuid,
                            rs.getBoolean("accept_friend_requests"),
                            rs.getBoolean("accept_party_invites"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new PlayerSettings(uuid, true, true); // default true
    }

    public void saveSettings(PlayerSettings settings) {
        String query = "INSERT INTO `octopus_partys_settings` (`uuid`, `accept_friend_requests`, `accept_party_invites`) "
                +
                "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE " +
                "`accept_friend_requests` = VALUES(`accept_friend_requests`), " +
                "`accept_party_invites` = VALUES(`accept_party_invites`);";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, settings.getUuid().toString());
            ps.setBoolean(2, settings.isAcceptFriendRequests());
            ps.setBoolean(3, settings.isAcceptPartyInvites());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
