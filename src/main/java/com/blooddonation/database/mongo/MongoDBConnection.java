package com.blooddonation.database.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * MongoDB connection manager (singleton).
 */
public class MongoDBConnection {
    private static final Logger logger = LoggerFactory.getLogger(MongoDBConnection.class);

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME     = "blood_donation_system";

    private static MongoDBConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private boolean available = false;

    private MongoDBConnection() {
        connect();
    }

    public static synchronized MongoDBConnection getInstance() {
        if (instance == null) instance = new MongoDBConnection();
        return instance;
    }

    private void connect() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database    = mongoClient.getDatabase(DATABASE_NAME);
            // Ping to verify
            database.runCommand(new org.bson.Document("ping", 1));
            available = true;
            logger.info("MongoDB connection established: {}", DATABASE_NAME);
        } catch (Exception e) {
            available = false;
            logger.error("Failed to connect to MongoDB: {}", e.getMessage());
        }
    }

    public MongoDatabase getDatabase() { return database; }
    public boolean isAvailable()       { return available; }

    public boolean testConnection() {
        try {
            database.runCommand(new org.bson.Document("ping", 1));
            available = true;
            return true;
        } catch (Exception e) {
            available = false;
            logger.error("MongoDB ping failed: {}", e.getMessage());
            return false;
        }
    }

    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            logger.info("MongoDB connection closed.");
        }
    }
}
