package com.blooddonation.models;

import java.time.LocalDateTime;

/**
 * Donation model.
 */
public class Donation {
    private int donationId;
    private int donorId;
    private int requestId;
    private LocalDateTime donationDate;
    private int unitsDonated;
    private String status;

    // Joined fields for display
    private String donorName;
    private String bloodGroupName;
    private String hospitalName;

    public Donation() {}

    public Donation(int donationId, int donorId, int requestId, LocalDateTime donationDate,
                    int unitsDonated, String status) {
        this.donationId = donationId;
        this.donorId = donorId;
        this.requestId = requestId;
        this.donationDate = donationDate;
        this.unitsDonated = unitsDonated;
        this.status = status;
    }

    public int getDonationId() { return donationId; }
    public void setDonationId(int donationId) { this.donationId = donationId; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public LocalDateTime getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDateTime donationDate) { this.donationDate = donationDate; }

    public int getUnitsDonated() { return unitsDonated; }
    public void setUnitsDonated(int unitsDonated) { this.unitsDonated = unitsDonated; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getBloodGroupName() { return bloodGroupName; }
    public void setBloodGroupName(String bloodGroupName) { this.bloodGroupName = bloodGroupName; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    @Override
    public String toString() {
        return "Donation{id=" + donationId + ", donor='" + donorName + "', units=" + unitsDonated + ", status='" + status + "'}";
    }
}
