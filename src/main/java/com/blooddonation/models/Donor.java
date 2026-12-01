package com.blooddonation.models;

import java.time.LocalDate;

/**
 * Donor model - Subclass of User.
 */
public class Donor {
    private int donorId;
    private int userId;
    private int bloodGroupId;
    private String availabilityStatus;
    private LocalDate lastDonationDate;

    // Joined fields for display
    private String userName;
    private String userEmail;
    private String userPhone;
    private String userAddress;
    private int userAge;
    private String userGender;
    private String bloodGroupName;

    public Donor() {}

    public Donor(int donorId, int userId, int bloodGroupId, String availabilityStatus, LocalDate lastDonationDate) {
        this.donorId = donorId;
        this.userId = userId;
        this.bloodGroupId = bloodGroupId;
        this.availabilityStatus = availabilityStatus;
        this.lastDonationDate = lastDonationDate;
    }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBloodGroupId() { return bloodGroupId; }
    public void setBloodGroupId(int bloodGroupId) { this.bloodGroupId = bloodGroupId; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getUserAddress() { return userAddress; }
    public void setUserAddress(String userAddress) { this.userAddress = userAddress; }

    public int getUserAge() { return userAge; }
    public void setUserAge(int userAge) { this.userAge = userAge; }

    public String getUserGender() { return userGender; }
    public void setUserGender(String userGender) { this.userGender = userGender; }

    public String getBloodGroupName() { return bloodGroupName; }
    public void setBloodGroupName(String bloodGroupName) { this.bloodGroupName = bloodGroupName; }

    @Override
    public String toString() {
        return "Donor{id=" + donorId + ", name='" + userName + "', blood='" + bloodGroupName + "', status='" + availabilityStatus + "'}";
    }
}
