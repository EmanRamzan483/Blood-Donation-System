package com.blooddonation;

import com.blooddonation.database.sql.*;
import com.blooddonation.models.*;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DAO unit tests (use mocks to avoid requiring a real DB connection).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DAOTest {

    // ── ValidationUtils tests (no DB needed) ─────────────────────────────────

    @Test @Order(1)
    void testEmailValidation() {
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidEmail("user@example.com"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidEmail("not-an-email"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidEmail(null));
    }

    @Test @Order(2)
    void testPhoneValidation() {
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidPhone("03001234567"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidPhone("123"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidPhone("abcdefghij"));
    }

    @Test @Order(3)
    void testAgeValidation() {
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidAge(25));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidAge(17));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidAge(66));
    }

    @Test @Order(4)
    void testBloodGroupValidation() {
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidBloodGroup("O+"));
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidBloodGroup("AB-"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidBloodGroup("X+"));
    }

    @Test @Order(5)
    void testUrgencyValidation() {
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidUrgency("Critical"));
        assertTrue(com.blooddonation.utils.ValidationUtils.isValidUrgency("High"));
        assertFalse(com.blooddonation.utils.ValidationUtils.isValidUrgency("Extreme"));
    }

    // ── Model mapping tests ───────────────────────────────────────────────────

    @Test @Order(6)
    void testUserModel() {
        User user = new User(1, "Ali Hassan", 25, "Male", "03111111111",
                "ali@test.com", "Karachi", "Donor");
        assertEquals(1, user.getUserId());
        assertEquals("Ali Hassan", user.getName());
        assertEquals(25, user.getAge());
        assertEquals("Donor", user.getUserType());
    }

    @Test @Order(7)
    void testDonorModel() {
        Donor donor = new Donor();
        donor.setDonorId(5);
        donor.setBloodGroupId(1);
        donor.setAvailabilityStatus("Available");
        donor.setBloodGroupName("O+");
        assertEquals("O+", donor.getBloodGroupName());
        assertEquals("Available", donor.getAvailabilityStatus());
    }

    @Test @Order(8)
    void testBloodRequestModel() {
        BloodRequest req = new BloodRequest(1, 1, 1, 3, java.time.LocalDateTime.now(), "Critical", "Pending");
        assertEquals("Critical", req.getUrgencyLevel());
        assertEquals("Pending", req.getStatus());
        assertEquals(3, req.getUnitsRequired());
    }

    @Test @Order(9)
    void testDonationModel() {
        Donation d = new Donation();
        d.setDonationId(10);
        d.setUnitsDonated(2);
        d.setStatus("Successful");
        assertEquals(10, d.getDonationId());
        assertEquals(2, d.getUnitsDonated());
    }

    @Test @Order(10)
    void testNotificationModel() {
        Notification n = new Notification(1, 5, 2, "Test message", java.time.LocalDateTime.now(), false);
        assertFalse(n.isRead());
        assertEquals("Test message", n.getMessage());
        n.setRead(true);
        assertTrue(n.isRead());
    }

    // ── DateUtils tests ────────────────────────────────────────────────────────

    @Test @Order(11)
    void testCanDonateAgain() {
        assertTrue(com.blooddonation.utils.DateUtils.canDonateAgain(null));
        assertFalse(com.blooddonation.utils.DateUtils.canDonateAgain(java.time.LocalDate.now().minusDays(30)));
        assertTrue(com.blooddonation.utils.DateUtils.canDonateAgain(java.time.LocalDate.now().minusDays(91)));
    }

    @Test @Order(12)
    void testDateFormatting() {
        String formatted = com.blooddonation.utils.DateUtils.formatDate(java.time.LocalDate.of(2024, 1, 15));
        assertEquals("2024-01-15", formatted);
    }
}
