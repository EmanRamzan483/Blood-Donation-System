package com.blooddonation.services;

import com.blooddonation.database.sql.HospitalDAO;
import com.blooddonation.database.sql.UserDAO;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.Hospital;
import com.blooddonation.models.User;
import com.blooddonation.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for hospital operations.
 */
public class HospitalService {
    private static final Logger logger = LoggerFactory.getLogger(HospitalService.class);

    private final UserDAO     userDAO     = new UserDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final DatabaseSyncManager sync = new DatabaseSyncManager();

    public Hospital createHospital(String hospitalName, String contactNo, String email,
                                   String address, int locationId) throws Exception {
        if (!ValidationUtils.isNotBlank(hospitalName))
            throw new IllegalArgumentException("Hospital name is required.");
        if (!ValidationUtils.isValidPhone(contactNo))
            throw new IllegalArgumentException("Contact number must be 10-15 digits.");
        if (!ValidationUtils.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email format.");
        if (userDAO.existsByEmail(email))
            throw new IllegalArgumentException("Email already registered.");
        if (userDAO.existsByPhone(contactNo))
            throw new IllegalArgumentException("Phone already registered.");

        User user = new User(0, hospitalName, 30, "Other", contactNo, email, address, "Hospital");
        int userId = userDAO.create(user);

        Hospital hospital = new Hospital(0, userId, locationId, hospitalName, contactNo);
        int hospitalId = hospitalDAO.create(hospital);
        hospital.setHospitalId(hospitalId);

        sync.syncHospital(hospitalDAO.getById(hospitalId));
        logger.info("Hospital created: {} (ID {})", hospitalName, hospitalId);
        return hospitalDAO.getById(hospitalId);
    }

    public List<Hospital> getAllHospitals() throws SQLException {
        return hospitalDAO.getAll();
    }

    public Hospital getHospitalById(int id) throws SQLException {
        return hospitalDAO.getById(id);
    }

    public List<Hospital> searchHospitals(String query) throws SQLException {
        return hospitalDAO.search(query);
    }

    public void updateHospital(Hospital hospital, String name, String contactNo,
                               String email, String address, int locationId) throws Exception {
        if (!ValidationUtils.isNotBlank(name))
            throw new IllegalArgumentException("Hospital name is required.");
        if (!ValidationUtils.isValidPhone(contactNo))
            throw new IllegalArgumentException("Contact number must be 10-15 digits.");

        User user = userDAO.getById(hospital.getUserId());
        user.setName(name); user.setPhone(contactNo);
        user.setEmail(email); user.setAddress(address);
        userDAO.update(user);

        hospital.setHospitalName(name);
        hospital.setContactNo(contactNo);
        hospital.setLocationId(locationId);
        hospitalDAO.update(hospital);

        sync.syncHospital(hospitalDAO.getById(hospital.getHospitalId()));
        logger.info("Hospital updated: ID {}", hospital.getHospitalId());
    }

    public void deleteHospital(int hospitalId) throws Exception {
        Hospital h = hospitalDAO.getById(hospitalId);
        if (h == null) throw new IllegalArgumentException("Hospital not found.");
        int userId = h.getUserId();
        hospitalDAO.delete(hospitalId);
        userDAO.delete(userId);
        sync.removeHospital(hospitalId);
        logger.info("Hospital deleted: ID {}", hospitalId);
    }

    public int getTotalCount() throws SQLException { return hospitalDAO.getTotalCount(); }
}
