package com.blooddonation.services;

import com.blooddonation.database.sql.BloodRequestDAO;
import com.blooddonation.database.sql.DonationDAO;
import com.blooddonation.database.sql.DonorDAO;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.BloodRequest;
import com.blooddonation.models.Donation;
import com.blooddonation.models.Donor;
import com.blooddonation.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for donation operations.
 */
public class DonationService {
    private static final Logger logger = LoggerFactory.getLogger(DonationService.class);

    private final DonationDAO    donationDAO = new DonationDAO();
    private final DonorDAO       donorDAO    = new DonorDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DatabaseSyncManager sync   = new DatabaseSyncManager();
    private final NotificationService notificationService = new NotificationService();

    public Donation recordDonation(int donorId, int requestId, int unitsDonated) throws Exception {
        if (!ValidationUtils.isValidUnits(unitsDonated))
            throw new IllegalArgumentException("Units donated must be a positive integer.");

        Donor donor = donorDAO.getById(donorId);
        if (donor == null) throw new IllegalArgumentException("Donor not found.");
        if (!"Available".equals(donor.getAvailabilityStatus()))
            throw new IllegalArgumentException("Donor is not currently available for donation.");

        BloodRequest request = requestDAO.getById(requestId);
        if (request == null) throw new IllegalArgumentException("Blood request not found.");
        if ("Cancelled".equals(request.getStatus()) || "Completed".equals(request.getStatus()))
            throw new IllegalArgumentException("Blood request is no longer active.");
        if (donor.getBloodGroupId() != request.getBloodGroupId())
            throw new IllegalArgumentException("Blood group mismatch between donor and request.");

        // Create donation
        Donation donation = new Donation(0, donorId, requestId, LocalDateTime.now(), unitsDonated, "Pending");
        int donationId = donationDAO.create(donation);
        donation.setDonationId(donationId);

        // Update donor status
        donor.setAvailabilityStatus("Recently Donated");
        donor.setLastDonationDate(LocalDate.now());
        donorDAO.update(donor);

        // Update request status
        updateRequestStatusAfterDonation(request, unitsDonated);

        Donation created = donationDAO.getById(donationId);
        sync.syncDonation(created);
        sync.syncDonor(donorDAO.getById(donorId));

        notificationService.notifyDonationRecorded(created);
        logger.info("Donation recorded: ID {}", donationId);
        return created;
    }

    private void updateRequestStatusAfterDonation(BloodRequest request, int newUnits) throws SQLException {
        // Count total successful/pending units for this request
        List<Donation> existing = donationDAO.getByRequestId(request.getRequestId());
        int totalDonated = existing.stream().mapToInt(Donation::getUnitsDonated).sum() + newUnits;
        String newStatus;
        if (totalDonated >= request.getUnitsRequired()) newStatus = "Completed";
        else if (totalDonated > 0) newStatus = "Partial";
        else newStatus = "Pending";
        requestDAO.updateStatus(request.getRequestId(), newStatus);
        sync.syncRequest(requestDAO.getById(request.getRequestId()));
    }

    public List<Donation> getAllDonations() throws SQLException { return donationDAO.getAll(); }

    public Donation getDonationById(int id) throws SQLException { return donationDAO.getById(id); }

    public List<Donation> getDonationsByDonor(int donorId) throws SQLException {
        return donationDAO.getByDonorId(donorId);
    }

    public List<Donation> getDonationsByRequest(int requestId) throws SQLException {
        return donationDAO.getByRequestId(requestId);
    }

    public List<Donation> searchDonations(String donorName, String status) throws SQLException {
        return donationDAO.search(donorName, status);
    }

    public void updateDonationStatus(int donationId, String newStatus) throws Exception {
        if (!ValidationUtils.isValidDonationStatus(newStatus))
            throw new IllegalArgumentException("Invalid donation status: " + newStatus);
        donationDAO.updateStatus(donationId, newStatus);
        Donation updated = donationDAO.getById(donationId);
        sync.syncDonation(updated);

        // If declined, set donor back to available
        if ("Declined".equals(newStatus) || "Failed".equals(newStatus)) {
            Donor donor = donorDAO.getById(updated.getDonorId());
            if (donor != null && "Recently Donated".equals(donor.getAvailabilityStatus())) {
                donor.setAvailabilityStatus("Available");
                donor.setLastDonationDate(null);
                donorDAO.update(donor);
                sync.syncDonor(donorDAO.getById(donor.getDonorId()));
            }
        }
        logger.info("Donation {} status → {}", donationId, newStatus);
    }

    public void deleteDonation(int donationId) throws Exception {
        donationDAO.delete(donationId);
        sync.removeDonation(donationId);
        logger.info("Donation deleted: ID {}", donationId);
    }

    public int getTotalCount() throws SQLException { return donationDAO.getTotalCount(); }
}
