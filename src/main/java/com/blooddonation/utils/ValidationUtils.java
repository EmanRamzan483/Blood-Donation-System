package com.blooddonation.utils;

import java.util.regex.Pattern;

/**
 * Centralised validation helpers used across the service layer.
 */
public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10,15}$");

    private ValidationUtils() {}

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidAge(int age) {
        return age >= 18 && age <= 65;
    }

    public static boolean isValidBloodGroup(String bg) {
        return bg != null && bg.matches("O[+-]|A[+-]|B[+-]|AB[+-]");
    }

    public static boolean isValidUnits(int units) {
        return units > 0;
    }

    public static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean isValidUrgency(String urgency) {
        return urgency != null && urgency.matches("Low|Medium|High|Critical");
    }

    public static boolean isValidDonorStatus(String status) {
        return status != null && status.matches("Available|Unavailable|Recently Donated");
    }

    public static boolean isValidRequestStatus(String status) {
        return status != null && status.matches("Pending|Partial|Completed|Cancelled");
    }

    public static boolean isValidDonationStatus(String status) {
        return status != null && status.matches("Successful|Failed|Pending|Declined");
    }

    public static boolean isValidAccessLevel(String level) {
        return level != null && level.matches("SuperAdmin|ModeratorAdmin|ViewOnlyAdmin");
    }

    /**
     * Validate all required fields for creating a user.
     * Returns an error message or null if valid.
     */
    public static String validateUserFields(String name, String ageStr, String gender,
                                            String phone, String email, String address) {
        if (!isNotBlank(name))    return "Name is required.";
        if (!isNotBlank(gender))  return "Gender is required.";
        if (!isNotBlank(address)) return "Address is required.";
        if (!isValidEmail(email)) return "Invalid email format.";
        if (!isValidPhone(phone)) return "Phone must be 10-15 digits.";
        try {
            int age = Integer.parseInt(ageStr.trim());
            if (!isValidAge(age)) return "Age must be between 18 and 65.";
        } catch (NumberFormatException e) {
            return "Age must be a valid integer.";
        }
        return null; // valid
    }
}
