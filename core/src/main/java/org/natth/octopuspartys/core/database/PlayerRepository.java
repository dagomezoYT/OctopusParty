package org.natth.octopuspartys.core.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class PlayerRepository {

    private final MySQLConnection mySQLConnection;
    private final Logger logger;

    public PlayerRepository(MySQLConnection mySQLConnection, Logger logger) {
        this.mySQLConnection = mySQLConnection;
        this.logger = logger;
    }

    public void createTables() {
        try (Connection conn = mySQLConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            // Preferences table
            stmt.execute("CREATE TABLE IF NOT EXISTS `octopus_partys_settings` (" +
                    "`uuid` VARCHAR(36) NOT NULL PRIMARY KEY," +
                    "`accept_friend_requests` TINYINT(1) DEFAULT 1," +
                    "`accept_party_invites` TINYINT(1) DEFAULT 1" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;");

            // Friends table
            stmt.execute("CREATE TABLE IF NOT EXISTS `octopus_partys_friends` (" +
                    "`player_uuid` VARCHAR(36) NOT NULL," +
                    "`friend_uuid` VARCHAR(36) NOT NULL," +
                    "PRIMARY KEY (`player_uuid`, `friend_uuid`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;");

            logger.info("[OctopusPartys] Database tables created/verified.");
        } catch (SQLException e) {
            logger.severe("[OctopusPartys] Error creating database tables: " + e.getMessage());
        }
    }

    public boolean areFriends(UUID player1, UUID player2) {
        String query = "SELECT 1 FROM `octopus_partys_friends` WHERE " +
                "(`player_uuid` = ? AND `friend_uuid` = ?) OR " +
                "(`player_uuid` = ? AND `friend_uuid` = ?) LIMIT 1;";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, player1.toString());
            ps.setString(2, player2.toString());
            ps.setString(3, player2.toString());
            ps.setString(4, player1.toString());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void addFriend(UUID player1, UUID player2) {
        String query = "INSERT IGNORE INTO `octopus_partys_friends` (`player_uuid`, `friend_uuid`) VALUES (?, ?), (?, ?);";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, player1.toString());
            ps.setString(2, player2.toString());
            ps.setString(3, player2.toString());
            ps.setString(4, player1.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeFriend(UUID player1, UUID player2) {
        String query = "DELETE FROM `octopus_partys_friends` WHERE " +
                "(`player_uuid` = ? AND `friend_uuid` = ?) OR " +
                "(`player_uuid` = ? AND `friend_uuid` = ?);";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, player1.toString());
            ps.setString(2, player2.toString());
            ps.setString(3, player2.toString());
            ps.setString(4, player1.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<UUID> getFriends(UUID player) {
        List<UUID> friends = new ArrayList<>();
        String query = "SELECT `friend_uuid` FROM `octopus_partys_friends` WHERE `player_uuid` = ?;";
        try (Connection conn = mySQLConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, player.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    friends.add(UUID.fromString(rs.getString("friend_uuid")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return friends;
    }
}
