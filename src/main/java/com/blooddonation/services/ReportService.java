package com.blooddonation.services;

import com.blooddonation.database.mongo.MongoQueryDAO;
import com.blooddonation.database.sql.QueryDAO;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service exposing all report and query functionality for the Reports panel.
 */
public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

    private final QueryDAO      sqlQueryDAO   = new QueryDAO();
    private final MongoQueryDAO mongoQueryDAO = new MongoQueryDAO();

    // ── SQL Queries ────────────────────────────────────────────────────────────

    public List<Map<String, Object>> getDonorsAboveAverage() {
        try { return sqlQueryDAO.getDonorsAboveAverageDonations(); }
        catch (SQLException e) { logger.error("Query 1 error", e); return new ArrayList<>(); }
    }

    public List<Map<String, Object>> getActiveUsersUnion() {
        try { return sqlQueryDAO.getActiveUsersUnion(); }
        catch (SQLException e) { logger.error("Query 2 error", e); return new ArrayList<>(); }
    }

    public List<Map<String, Object>> getBloodGroupsIntersect() {
        try { return sqlQueryDAO.getBloodGroupsWithDonorsAndRequests(); }
        catch (SQLException e) { logger.error("Query 3 error", e); return new ArrayList<>(); }
    }

    public List<Map<String, Object>> getHospitalDonorReport() {
        try { return sqlQueryDAO.getHospitalDonorFulfillmentReport(); }
        catch (SQLException e) { logger.error("Query 4 error", e); return new ArrayList<>(); }
    }

    public List<Map<String, Object>> executeCustomSQL(String sql) {
        try { return sqlQueryDAO.executeCustomQuery(sql); }
        catch (Exception e) { logger.error("Custom SQL error", e);
            List<Map<String, Object>> err = new ArrayList<>();
            err.add(Map.of("ERROR", e.getMessage()));
            return err;
        }
    }

    // ── MongoDB Queries ────────────────────────────────────────────────────────

    public List<Document> getDonorHistory(String bloodGroup) {
        return mongoQueryDAO.getDonorDonationHistory(bloodGroup);
    }

    public List<Document> getRequestsByUrgency() {
        return mongoQueryDAO.getRequestsByUrgencyLevel();
    }

    public List<Document> getHospitalBloodStats() {
        return mongoQueryDAO.getHospitalBloodStatistics();
    }

    public List<Document> executeCustomMQL(String collection, String pipeline) {
        return mongoQueryDAO.executeCustomPipeline(collection, pipeline);
    }
}
