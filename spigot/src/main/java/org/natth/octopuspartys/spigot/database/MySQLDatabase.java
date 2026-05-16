package org.natth.octopuspartys.spigot.database;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class MySQLDatabase implements IDatabase {

    private final OctopusPartysSpigot plugin;
    private Connection connection;
    private final String host, database, username, password;
    private final int port;
    private final boolean useSSL;

    public MySQLDatabase(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        FileConfiguration config = plugin.getConfig();
        this.host = config.getString("database.mysql.host", "localhost");
        this.port = config.getInt("database.mysql.port", 3306);
        this.database = config.getString("database.mysql.database", "octopus");
        this.username = config.getString("database.mysql.username", "root");
        this.password = config.getString("database.mysql.password", "");
        this.useSSL = config.getBoolean("database.mysql.useSSL", false);
    }

    @Override
    public boolean connect() {
        try {
            if (connection != null && !connection.isClosed()) {
                return true;
            }
            Class.forName("com.mysql.jdbc.Driver");
            String url = "jdbc:mysql://" + this.host + ":" + this.port + "/" + this.database + "?useSSL=" + this.useSSL
                    + "&autoReconnect=true";
            this.connection = DriverManager.getConnection(url, this.username, this.password);

            createTables();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "===========================================");
            plugin.getLogger().log(Level.SEVERE, "¡Fallo al conectar con MySQL!");
            plugin.getLogger().log(Level.SEVERE, "Por favor, verifica los datos en config.yml.");
            plugin.getLogger().log(Level.SEVERE, "Error: " + e.getMessage());
            plugin.getLogger().log(Level.SEVERE, "===========================================");
            return false;
        }
    }

    private void createTables() throws SQLException {
        String friendsTable = "CREATE TABLE IF NOT EXISTS octopus_friends (" +
                "uuid VARCHAR(36) NOT NULL, " +
                "friend_uuid VARCHAR(36) NOT NULL, " +
                "PRIMARY KEY(uuid, friend_uuid))";
        try (PreparedStatement ps = connection.prepareStatement(friendsTable)) {
            ps.execute();
        }
    }

    public Connection getConnection() {
        return connection;
    }

    @Override
    public List<UUID> getFriends(UUID player) {
        List<UUID> friends = new ArrayList<>();
        String sql = "SELECT friend_uuid FROM octopus_friends WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                friends.add(UUID.fromString(rs.getString("friend_uuid")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return friends;
    }

    @Override
    public void addFriend(UUID player, UUID friend) {
        String sql = "INSERT IGNORE INTO octopus_friends (uuid, friend_uuid) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.setString(2, friend.toString());
            ps.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeFriend(UUID player, UUID friend) {
        String sql = "DELETE FROM octopus_friends WHERE uuid = ? AND friend_uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.setString(2, friend.toString());
            ps.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
