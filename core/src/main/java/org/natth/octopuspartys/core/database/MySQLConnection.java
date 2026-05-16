package org.natth.octopuspartys.core.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class MySQLConnection {

    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    private final boolean useSSL;
    private final Logger logger;

    private Connection connection;

    public MySQLConnection(String host, int port, String database, String username, String password, boolean useSSL,
            Logger logger) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.useSSL = useSSL;
        this.logger = logger;
    }

    public synchronized void connect() throws SQLException, ClassNotFoundException {
        if (connection != null && !connection.isClosed()) {
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            Class.forName("com.mysql.jdbc.Driver");
        }

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=" + useSSL + "&autoReconnect=true";
        this.connection = DriverManager.getConnection(url, username, password);
        logger.info("[OctopusPartys] Database connected successfully!");
    }

    public synchronized void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("[OctopusPartys] Database disconnected successfully.");
            }
        } catch (SQLException e) {
            logger.severe("[OctopusPartys] Error closing database connection: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException | ClassNotFoundException e) {
            logger.severe("[OctopusPartys] Error getting database connection: " + e.getMessage());
        }
        return connection;
    }
}
