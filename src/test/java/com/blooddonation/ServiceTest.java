package com.blooddonation;

import com.blooddonation.models.*;
import com.blooddonation.utils.ValidationUtils;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Service layer unit tests (validation logic, model constraints).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ServiceTest {

    // ── DonorService validation ───────────────────────────────────────────────

    @Test @Order(1)
    void testValidUserFieldsPass() {
        String result = ValidationUtils.validateUserFields(
                "John Doe", "25", "Male", "03001234567", "john@example.com", "Karachi");
        assertNull(result, "Valid fields should return null (no error).");
    }

    @Test @Order(2)
    void testInvalidAgeRejected() {
        String result = ValidationUtils.validateUserFields(
                "Young", "15", "Male", "03001234567", "young@example.com", "Lahore");
        assertNotNull(result);
        assertTrue(result.contains("Age"));
    }

    @Test @Order(3)
    void testInvalidEmailRejected() {
        String result = ValidationUtils.validateUserFields(
                "Ali", "25", "Male", "03001234567", "not-an-email", "Karachi");
        assertNotNull(result);
        assertTrue(result.toLowerCase().contains("email"));
    }

    @Test @Order(4)
    void testInvalidPhoneRejected() {
        String result = ValidationUtils.validateUserFields(
                "Sara", "30", "Female", "abc", "sara@test.com", "Islamabad");
        assertNotNull(result);
        assertTrue(result.toLowerCase().contains("phone"));
    }

    @Test @Order(5)
    void testBlankNameRejected() {
        String result = ValidationUtils.validateUserFields(
                "", "28", "Male", "03001234567", "user@test.com", "Karachi");
        assertNotNull(result);
        assertTrue(result.toLowerCase().contains("name"));
    }

    // ── Status transition tests ───────────────────────────────────────────────

    @Test @Order(6)
    void testDonorStatusValues() {
        assertTrue(ValidationUtils.isValidDonorStatus("Available"));
        assertTrue(ValidationUtils.isValidDonorStatus("Unavailable"));
        assertTrue(ValidationUtils.isValidDonorStatus("Recently Donated"));
        assertFalse(ValidationUtils.isValidDonorStatus("Active"));
    }

    @Test @Order(7)
    void testRequestStatusValues() {
        assertTrue(ValidationUtils.isValidRequestStatus("Pending"));
        assertTrue(ValidationUtils.isValidRequestStatus("Partial"));
        assertTrue(ValidationUtils.isValidRequestStatus("Completed"));
        assertTrue(ValidationUtils.isValidRequestStatus("Cancelled"));
        assertFalse(ValidationUtils.isValidRequestStatus("Open"));
    }

    @Test @Order(8)
    void testDonationStatusValues() {
        assertTrue(ValidationUtils.isValidDonationStatus("Successful"));
        assertTrue(ValidationUtils.isValidDonationStatus("Failed"));
        assertTrue(ValidationUtils.isValidDonationStatus("Pending"));
        assertTrue(ValidationUtils.isValidDonationStatus("Declined"));
        assertFalse(ValidationUtils.isValidDonationStatus("Approved"));
    }

    @Test @Order(9)
    void testAccessLevelValues() {
        assertTrue(ValidationUtils.isValidAccessLevel("SuperAdmin"));
        assertTrue(ValidationUtils.isValidAccessLevel("ModeratorAdmin"));
        assertTrue(ValidationUtils.isValidAccessLevel("ViewOnlyAdmin"));
        assertFalse(ValidationUtils.isValidAccessLevel("Admin"));
    }

    // ── Units validation ──────────────────────────────────────────────────────

    @Test @Order(10)
    void testValidUnits() {
        assertTrue(ValidationUtils.isValidUnits(1));
        assertTrue(ValidationUtils.isValidUnits(100));
        assertFalse(ValidationUtils.isValidUnits(0));
        assertFalse(ValidationUtils.isValidUnits(-5));
    }

    // ── Donation eligibility (90-day rule) ────────────────────────────────────

    @Test @Order(11)
    void testDonationEligibility_NullDate() {
        assertTrue(com.blooddonation.utils.DateUtils.canDonateAgain(null),
                "Donor with no previous donation should be eligible.");
    }

    @Test @Order(12)
    void testDonationEligibility_TooRecent() {
        java.time.LocalDate recentDate = java.time.LocalDate.now().minusDays(45);
        assertFalse(com.blooddonation.utils.DateUtils.canDonateAgain(recentDate),
                "Donor who donated 45 days ago should NOT be eligible.");
    }

    @Test @Order(13)
    void testDonationEligibility_Eligible() {
        java.time.LocalDate oldDate = java.time.LocalDate.now().minusDays(120);
        assertTrue(com.blooddonation.utils.DateUtils.canDonateAgain(oldDate),
                "Donor who donated 120 days ago should be eligible.");
    }
}
