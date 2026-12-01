package com.blooddonation.services;

import com.blooddonation.database.sql.DonorDAO;
import com.blooddonation.database.sql.NotificationDAO;
import com.blooddonation.models.BloodRequest;
import com.blooddonation.models.Donation;
import com.blooddonation.models.Donor;
import com.blooddonation.models.Notification;
import com.blooddonation.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Service for creating and managing notifications.
 */
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    /** Notify all eligible donors when a new blood request is created. */
    public void notifyEligibleDonors(BloodRequest request) {
        try {
            List<Donor> eligible = donorDAO.getAvailableByBloodGroup(request.getBloodGroupId());
            for (Donor donor : eligible) {
                String msg = String.format(
                    "🩸 Blood Request Alert: %s urgency request for %s blood group from %s. " +
                    "Your donation could save a life! Request ID: %d",
                    request.getUrgencyLevel(), request.getBloodGroupName(),
                    request.getHospitalName(), request.getRequestId());
                createNotification(donor.getUserId(), request.getRequestId(), msg);
            }
            logger.info("Notified {} eligible donors for request {}", eligible.size(), request.getRequestId());
        } catch (Exception e) {
            logger.error("Failed to notify donors: {}", e.getMessage());
        }
    }

    /** Notify donor when their donation is recorded. */
    public void notifyDonationRecorded(Donation donation) {
        try {
            String msg = String.format(
                "✅ Thank you! Your donation of %d unit(s) has been recorded for Request ID: %d. Status: %s",
                donation.getUnitsDonated(), donation.getRequestId(), donation.getStatus());
            // Get userId from donorId — requires a join; we store donorName in the donation
            List<Donor> all = donorDAO.getAll();
            all.stream()
               .filter(d -> d.getDonorId() == donation.getDonorId())
               .findFirst()
               .ifPresent(d -> createNotification(d.getUserId(), donation.getRequestId(), msg));
        } catch (Exception e) {
            logger.error("Failed to send donation notification: {}", e.getMessage());
        }
    }

    private void createNotification(int userId, Integer requestId, String message) {
        try {
            Notification n = new Notification(0, userId, requestId, message, DateUtils.now(), false);
            notificationDAO.create(n);
        } catch (Exception e) {
            logger.error("Failed to create notification: {}", e.getMessage());
        }
    }

    public List<Notification> getAllNotifications() throws SQLException {
        return notificationDAO.getAll();
    }

    public List<Notification> getNotificationsForUser(int userId) throws SQLException {
        return notificationDAO.getByUserId(userId);
    }

    public int getUnreadCount() throws SQLException {
        return notificationDAO.getUnreadCount();
    }

    public void markAsRead(int notificationId) throws SQLException {
        notificationDAO.markAsRead(notificationId);
    }

    public void markAllAsRead() throws SQLException {
        notificationDAO.markAllAsRead();
    }
}
