package com.blooddonation.services;

import com.blooddonation.database.sql.BloodRequestDAO;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.BloodRequest;
import com.blooddonation.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for blood request operations.
 */
public class BloodRequestService {
    private static final Logger logger = LoggerFactory.getLogger(BloodRequestService.class);

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DatabaseSyncManager sync   = new DatabaseSyncManager();
    private final NotificationService notificationService = new NotificationService();

    public BloodRequest createRequest(int hospitalId, int bloodGroupId, int unitsRequired,
                                      String urgencyLevel) throws Exception {
        if (!ValidationUtils.isValidUnits(unitsRequired))
            throw new IllegalArgumentException("Units required must be a positive integer.");
        if (!ValidationUtils.isValidUrgency(urgencyLevel))
            throw new IllegalArgumentException("Invalid urgency level.");

        BloodRequest req = new BloodRequest(0, hospitalId, bloodGroupId, unitsRequired,
                LocalDateTime.now(), urgencyLevel, "Pending");
        int requestId = requestDAO.create(req);
        req.setRequestId(requestId);

        BloodRequest created = requestDAO.getById(requestId);
        sync.syncRequest(created);

        // Notify eligible donors
        notificationService.notifyEligibleDonors(created);

        logger.info("Blood request created: ID {}", requestId);
        return created;
    }

    public List<BloodRequest> getAllRequests() throws SQLException {
        return requestDAO.getAll();
    }

    public BloodRequest getRequestById(int id) throws SQLException {
        return requestDAO.getById(id);
    }

    public List<BloodRequest> searchRequests(String hospital, String bloodGroup,
                                             String urgency, String status) throws SQLException {
        return requestDAO.search(hospital, bloodGroup, urgency, status);
    }

    public List<BloodRequest> getRequestsByHospital(int hospitalId) throws SQLException {
        return requestDAO.getByHospitalId(hospitalId);
    }

    public void updateStatus(int requestId, String newStatus) throws Exception {
        if (!ValidationUtils.isValidRequestStatus(newStatus))
            throw new IllegalArgumentException("Invalid request status: " + newStatus);
        requestDAO.updateStatus(requestId, newStatus);
        BloodRequest updated = requestDAO.getById(requestId);
        sync.syncRequest(updated);
        logger.info("Request {} status → {}", requestId, newStatus);
    }

    public void cancelRequest(int requestId) throws Exception {
        updateStatus(requestId, "Cancelled");
    }

    public void deleteRequest(int requestId) throws Exception {
        requestDAO.delete(requestId);
        sync.removeRequest(requestId);
        logger.info("Request deleted: ID {}", requestId);
    }

    public int getPendingCount() throws SQLException { return requestDAO.getPendingCount(); }
}
