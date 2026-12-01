package com.blooddonation;

import com.blooddonation.database.mongo.MongoDBConnection;
import com.blooddonation.database.sql.OracleConnection;
import com.blooddonation.database.sql.*;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.BloodGroup;
import com.blooddonation.ui.MainWindow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.List;

/**
 * Application entry point.
 *
 * Startup sequence:
 * 1. Test Oracle connection — exit on failure
 * 2. Test MongoDB connection — warn on failure (non-fatal)
 * 3. Seed sample data if blood groups table is empty
 * 4. If first run, push SQL data to MongoDB
 * 5. Launch GUI on Event Dispatch Thread
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Apply system look and feel as base, then override with dark theme
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("TabbedPane.selected",    new java.awt.Color(34, 36, 58));
            UIManager.put("TabbedPane.background",  new java.awt.Color(26, 28, 46));
            UIManager.put("TabbedPane.foreground",  new java.awt.Color(230, 230, 240));
            UIManager.put("OptionPane.background",  new java.awt.Color(26, 28, 46));
            UIManager.put("Panel.background",       new java.awt.Color(26, 28, 46));
            UIManager.put("Button.background",      new java.awt.Color(34, 36, 58));
            UIManager.put("Button.foreground",      new java.awt.Color(230, 230, 240));
            UIManager.put("Label.foreground",       new java.awt.Color(230, 230, 240));
            UIManager.put("TextField.background",   new java.awt.Color(34, 36, 58));
            UIManager.put("TextField.foreground",   new java.awt.Color(230, 230, 240));
            UIManager.put("ComboBox.background",    new java.awt.Color(34, 36, 58));
            UIManager.put("ComboBox.foreground",    new java.awt.Color(230, 230, 240));
            UIManager.put("ScrollPane.background",  new java.awt.Color(26, 28, 46));
            UIManager.put("ToolTip.background",     new java.awt.Color(34, 36, 58));
            UIManager.put("ToolTip.foreground",     new java.awt.Color(230, 230, 240));
        } catch (Exception e) {
            logger.warn("Could not set look and feel: {}", e.getMessage());
        }

        // ── Step 1: Oracle ────────────────────────────────────────────────────
        logger.info("Initialising Oracle SQL connection...");
        OracleConnection oracleConn = OracleConnection.getInstance();
        if (!oracleConn.isAvailable()) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "❌ Cannot connect to Oracle database.\n\n" +
                        "Please ensure Oracle XE is running on localhost:1521\n" +
                        "and the db_schema.sql has been executed.\n\n" +
                        "Connection URL: jdbc:oracle:thin:@localhost:1521:XE\n" +
                        "Username: system",
                        "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
            return;
        }
        logger.info("Oracle SQL: Connected ✓");

        // ── Step 2: MongoDB ───────────────────────────────────────────────────
        logger.info("Initialising MongoDB connection...");
        MongoDBConnection mongoConn = MongoDBConnection.getInstance();
        if (!mongoConn.isAvailable()) {
            logger.warn("MongoDB is not available — MongoDB features will be disabled.");
        } else {
            logger.info("MongoDB: Connected ✓");
        }

        // ── Step 3: Seed data if needed ───────────────────────────────────────
        try {
            BloodGroupDAO bgDAO = new BloodGroupDAO();
            List<BloodGroup> existing = bgDAO.getAll();
            if (existing.isEmpty()) {
                logger.info("Database appears empty — seeding sample data...");
                seedSampleData();
                logger.info("Sample data seeded ✓");
            }
        } catch (Exception e) {
            logger.error("Failed to check/seed sample data: {}", e.getMessage());
        }

        // ── Step 4: Initial sync if MongoDB available ─────────────────────────
        if (mongoConn.isAvailable()) {
            new Thread(() -> {
                try {
                    logger.info("Running initial SQL→MongoDB sync...");
                    new DatabaseSyncManager().syncSQLtoMongoDB();
                    logger.info("Initial sync completed ✓");
                } catch (Exception e) {
                    logger.error("Initial sync failed: {}", e.getMessage());
                }
            }, "initial-sync").start();
        }

        // ── Step 5: Launch GUI ────────────────────────────────────────────────
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
            logger.info("Application started successfully.");
        });
    }

    /**
     * Insert blood groups, locations, and sample users/donors/hospitals if the database is empty.
     * These inserts mirror the sample data in db_schema.sql but are run programmatically as a fallback.
     */
    private static void seedSampleData() throws Exception {
        BloodGroupDAO bgDAO = new BloodGroupDAO();
        LocationDAO   locDAO = new LocationDAO();
        UserDAO       userDAO = new UserDAO();
        DonorDAO      donorDAO = new DonorDAO();
        HospitalDAO   hospDAO = new HospitalDAO();
        AdminDAO      adminDAO = new AdminDAO();

        // Blood groups
        String[] groups = {"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"};
        for (String g : groups) {
            BloodGroup bg = new BloodGroup(0, g);
            bgDAO.create(bg);
        }

        // Locations
        String[][] locs = {{"Karachi","Clifton"},{"Karachi","DHA"},{"Karachi","Gulshan"},
                           {"Lahore","Gulberg"},{"Lahore","DHA"},{"Islamabad","F-10"},
                           {"Islamabad","G-9"},{"Peshawar","Hayatabad"}};
        for (String[] l : locs) {
            com.blooddonation.models.Location loc = new com.blooddonation.models.Location(0, l[0], l[1]);
            locDAO.create(loc);
        }

        // Admin user
        com.blooddonation.models.User adminUser = new com.blooddonation.models.User(
                0, "Super Admin", 30, "Male", "03001000000", "admin@bds.com", "System HQ", "Admin");
        int adminUserId = userDAO.create(adminUser);
        com.blooddonation.models.Admin admin = new com.blooddonation.models.Admin(0, adminUserId, "SuperAdmin");
        adminDAO.create(admin);

        // Hospital
        com.blooddonation.models.User hospUser = new com.blooddonation.models.User(
                0, "Aga Khan Hospital", 35, "Other", "02134930051", "agakhan@hospital.com",
                "Stadium Road, Karachi", "Hospital");
        int hospUserId = userDAO.create(hospUser);
        com.blooddonation.models.Hospital hosp = new com.blooddonation.models.Hospital(
                0, hospUserId, 1, "Aga Khan Hospital", "02134930051");
        hospDAO.create(hosp);

        // Donors
        String[][] donorData = {
            {"Ali Hassan",    "28","Male",  "03111111111","ali.hassan@email.com",  "Clifton","1"},
            {"Sara Ahmed",    "25","Female","03222222222","sara.ahmed@email.com",   "Lahore", "3"},
            {"Usman Khan",    "32","Male",  "03333333333","usman.khan@email.com",   "Islamabad","5"},
            {"Fatima Malik",  "27","Female","03444444444","fatima.malik@email.com", "Karachi","2"},
        };
        for (String[] d : donorData) {
            com.blooddonation.models.User du = new com.blooddonation.models.User(
                    0, d[0], Integer.parseInt(d[1]), d[2], d[3], d[4], d[5], "Donor");
            int duid = userDAO.create(du);
            com.blooddonation.models.Donor donor = new com.blooddonation.models.Donor(
                    0, duid, Integer.parseInt(d[6]), "Available", null);
            donorDAO.create(donor);
        }
    }
}
