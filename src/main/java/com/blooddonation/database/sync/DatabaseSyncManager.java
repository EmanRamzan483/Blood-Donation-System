package com.blooddonation.database.sync;

import com.blooddonation.database.mongo.*;
import com.blooddonation.database.sql.*;
import com.blooddonation.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages bidirectional synchronisation between Oracle SQL and MongoDB.
 * SQL is the source of truth for conflict resolution.
 */
public class DatabaseSyncManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseSyncManager.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserDAO userDAO         = new UserDAO();
    private final DonorDAO donorDAO       = new DonorDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    private final UserMongoDAO userMongoDAO           = new UserMongoDAO();
    private final DonorMongoDAO donorMongoDAO         = new DonorMongoDAO();
    private final HospitalMongoDAO hospitalMongoDAO   = new HospitalMongoDAO();
    private final BloodRequestMongoDAO requestMongoDAO = new BloodRequestMongoDAO();
    private final DonationMongoDAO donationMongoDAO   = new DonationMongoDAO();

    private final List<String> syncLog = new ArrayList<>();

    /**
     * Full sync: push all SQL data → MongoDB (SQL is authoritative).
     */
    public List<String> syncSQLtoMongoDB() {
        syncLog.clear();
        log("=== Sync SQL → MongoDB started at " + LocalDateTime.now().format(FMT) + " ===");
        try {
            syncUsers();
            syncDonors();
            syncHospitals();
            syncBloodRequests();
            syncDonations();
            log("=== Sync completed successfully ===");
        } catch (Exception e) {
            log("ERROR during sync: " + e.getMessage());
            logger.error("Sync SQL→Mongo failed", e);
        }
        return new ArrayList<>(syncLog);
    }

    private void syncUsers() throws SQLException {
        List<User> users = userDAO.getAll();
        userMongoDAO.deleteAll();
        for (User u : users) userMongoDAO.upsert(u);
        log("Synced " + users.size() + " users.");
    }

    private void syncDonors() throws SQLException {
        List<Donor> donors = donorDAO.getAll();
        donorMongoDAO.deleteAll();
        for (Donor d : donors) donorMongoDAO.upsert(d);
        log("Synced " + donors.size() + " donors.");
    }

    private void syncHospitals() throws SQLException {
        List<Hospital> hospitals = hospitalDAO.getAll();
        hospitalMongoDAO.deleteAll();
        for (Hospital h : hospitals) hospitalMongoDAO.upsert(h);
        log("Synced " + hospitals.size() + " hospitals.");
    }

    private void syncBloodRequests() throws SQLException {
        List<BloodRequest> requests = requestDAO.getAll();
        requestMongoDAO.deleteAll();
        for (BloodRequest r : requests) requestMongoDAO.upsert(r);
        log("Synced " + requests.size() + " blood requests.");
    }

    private void syncDonations() throws SQLException {
        List<Donation> donations = donationDAO.getAll();
        donationMongoDAO.deleteAll();
        for (Donation d : donations) donationMongoDAO.upsert(d);
        log("Synced " + donations.size() + " donations.");
    }

    /** Quick partial sync for a single donor record. */
    public void syncDonor(Donor donor) { donorMongoDAO.upsert(donor); }

    /** Quick partial sync for a single hospital record. */
    public void syncHospital(Hospital hospital) { hospitalMongoDAO.upsert(hospital); }

    /** Quick partial sync for a single blood request. */
    public void syncRequest(BloodRequest req) { requestMongoDAO.upsert(req); }

    /** Quick partial sync for a single donation. */
    public void syncDonation(Donation donation) { donationMongoDAO.upsert(donation); }

    /** Remove a donor from MongoDB. */
    public void removeDonor(int donorId) { donorMongoDAO.deleteBySqlId(donorId); }

    /** Remove a hospital from MongoDB. */
    public void removeHospital(int hospitalId) { hospitalMongoDAO.deleteBySqlId(hospitalId); }

    /** Remove a blood request from MongoDB. */
    public void removeRequest(int requestId) { requestMongoDAO.deleteBySqlId(requestId); }

    /** Remove a donation from MongoDB. */
    public void removeDonation(int donationId) { donationMongoDAO.deleteBySqlId(donationId); }

    private void log(String msg) {
        syncLog.add(msg);
        logger.info(msg);
    }
}
