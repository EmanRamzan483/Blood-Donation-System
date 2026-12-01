package com.blooddonation.services;

import com.blooddonation.database.sql.DonorDAO;
import com.blooddonation.database.sql.UserDAO;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.Donor;
import com.blooddonation.models.User;
import com.blooddonation.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for donor operations.
 */
public class DonorService {
    private static final Logger logger = LoggerFactory.getLogger(DonorService.class);

    private final UserDAO userDAO   = new UserDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final DatabaseSyncManager sync = new DatabaseSyncManager();

    /**
     * Register a new donor (creates both User and Donor records in SQL, then syncs to Mongo).
     */
    public Donor createDonor(String name, int age, String gender, String phone, String email,
                             String address, int bloodGroupId, String availabilityStatus) throws Exception {
        // Validate
        String error = ValidationUtils.validateUserFields(name, String.valueOf(age), gender, phone, email, address);
        if (error != null) throw new IllegalArgumentException(error);
        if (userDAO.existsByEmail(email)) throw new IllegalArgumentException("Email already registered.");
        if (userDAO.existsByPhone(phone)) throw new IllegalArgumentException("Phone already registered.");

        // Insert user
        User user = new User(0, name, age, gender, phone, email, address, "Donor");
        int userId = userDAO.create(user);
        user.setUserId(userId);

        // Insert donor
        Donor donor = new Donor(0, userId, bloodGroupId, availabilityStatus, null);
        int donorId = donorDAO.create(donor);
        donor.setDonorId(donorId);

        // Sync
        sync.syncDonor(donorDAO.getById(donorId));
        logger.info("Donor created: {} (ID {})", name, donorId);
        return donorDAO.getById(donorId);
    }

    public List<Donor> getAllDonors() throws SQLException {
        return donorDAO.getAll();
    }

    public Donor getDonorById(int id) throws SQLException {
        return donorDAO.getById(id);
    }

    public List<Donor> searchDonors(String name, String bloodGroup, String status) throws SQLException {
        return donorDAO.searchDonors(name, bloodGroup, status);
    }

    public List<Donor> getAvailableByBloodGroup(int bloodGroupId) throws SQLException {
        return donorDAO.getAvailableByBloodGroup(bloodGroupId);
    }

    public void updateDonor(Donor donor, String name, int age, String gender, String phone,
                            String email, String address, int bloodGroupId, String status) throws Exception {
        String error = ValidationUtils.validateUserFields(name, String.valueOf(age), gender, phone, email, address);
        if (error != null) throw new IllegalArgumentException(error);

        User user = userDAO.getById(donor.getUserId());
        if (!user.getEmail().equals(email) && userDAO.existsByEmail(email))
            throw new IllegalArgumentException("Email already in use by another user.");
        if (!user.getPhone().equals(phone) && userDAO.existsByPhone(phone))
            throw new IllegalArgumentException("Phone already in use by another user.");

        user.setName(name); user.setAge(age); user.setGender(gender);
        user.setPhone(phone); user.setEmail(email); user.setAddress(address);
        userDAO.update(user);

        donor.setBloodGroupId(bloodGroupId);
        donor.setAvailabilityStatus(status);
        donorDAO.update(donor);

        sync.syncDonor(donorDAO.getById(donor.getDonorId()));
        logger.info("Donor updated: ID {}", donor.getDonorId());
    }

    public void deleteDonor(int donorId) throws Exception {
        Donor d = donorDAO.getById(donorId);
        if (d == null) throw new IllegalArgumentException("Donor not found.");
        int userId = d.getUserId();
        donorDAO.delete(donorId);
        userDAO.delete(userId);
        sync.removeDonor(donorId);
        logger.info("Donor deleted: ID {}", donorId);
    }

    public int getTotalDonorCount() throws SQLException { return donorDAO.getTotalCount(); }
    public int getAvailableDonorCount() throws SQLException { return donorDAO.getAvailableCount(); }
}
