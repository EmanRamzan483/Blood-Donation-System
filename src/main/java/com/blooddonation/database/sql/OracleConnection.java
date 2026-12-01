package com.blooddonation.database.sql;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Oracle database connection manager with basic connection pooling.
 */
public class OracleConnection {
    private static final Logger logger = LoggerFactory.getLogger(OracleConnection.class);

    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USERNAME = "bloodbank";
    private static final String PASSWORD = "BloodBank123"; // ← SET THIS to your Oracle system password
    private static final int POOL_SIZE = 5;

    private static OracleConnection instance;
    private final List<Connection> connectionPool = new ArrayList<>();
    private boolean available = false;

    private OracleConnection() {
        initPool();
    }

    /** Singleton accessor */
    public static synchronized OracleConnection getInstance() {
        if (instance == null)
            instance = new OracleConnection();
        return instance;
    }

    private void initPool() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            for (int i = 0; i < POOL_SIZE; i++) {
                connectionPool.add(createConnection());
            }
            available = true;
            logger.info("Oracle connection pool initialised with {} connections.", POOL_SIZE);
        } catch (ClassNotFoundException e) {
            logger.error("Oracle JDBC driver not found: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("Failed to initialise Oracle connection pool: {}", e.getMessage());
        }
    }

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Borrow a connection from the pool.
     * Falls back to creating a fresh connection if the pool is exhausted.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (!connectionPool.isEmpty()) {
            Connection conn = connectionPool.remove(connectionPool.size() - 1);
            try {
                if (conn == null || conn.isClosed())
                    conn = createConnection();
            } catch (SQLException e) {
                conn = createConnection();
            }
            return conn;
        }
        // Pool exhausted – create on demand
        return createConnection();
    }

    /**
     * Return a connection to the pool.
     */
    public synchronized void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed())
                    connectionPool.add(conn);
            } catch (SQLException e) {
                logger.warn("Error checking connection state: {}", e.getMessage());
            }
        }
    }

    /** @return true if the Oracle database is reachable. */
    public boolean isAvailable() {
        return available;
    }

    /** Test connectivity. */
    public boolean testConnection() {
        try {
            Connection conn = createConnection();
            conn.close();
            available = true;
            return true;
        } catch (SQLException e) {
            available = false;
            logger.error("Oracle connection test failed: {}", e.getMessage());
            return false;
        }
    }

    /** Close all pooled connections. */
    public synchronized void closeAll() {
        for (Connection c : connectionPool) {
            try {
                if (c != null && !c.isClosed())
                    c.close();
            } catch (SQLException e) {
                logger.warn("Error closing connection: {}", e.getMessage());
            }
        }
        connectionPool.clear();
        logger.info("All Oracle connections closed.");
    }
}
