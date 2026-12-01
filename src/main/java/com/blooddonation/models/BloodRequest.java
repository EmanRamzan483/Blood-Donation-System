package com.blooddonation.models;

import java.time.LocalDateTime;

/**
 * BloodRequest model.
 */
public class BloodRequest {
    private int requestId;
    private int hospitalId;
    private int bloodGroupId;
    private int unitsRequired;
    private LocalDateTime requestDate;
    private String urgencyLevel;
    private String status;

    // Joined fields for display
    private String hospitalName;
    private String bloodGroupName;

    public BloodRequest() {}

    public BloodRequest(int requestId, int hospitalId, int bloodGroupId, int unitsRequired,
                        LocalDateTime requestDate, String urgencyLevel, String status) {
        this.requestId = requestId;
        this.hospitalId = hospitalId;
        this.bloodGroupId = bloodGroupId;
        this.unitsRequired = unitsRequired;
        this.requestDate = requestDate;
        this.urgencyLevel = urgencyLevel;
        this.status = status;
    }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getHospitalId() { return hospitalId; }
    public void setHospitalId(int hospitalId) { this.hospitalId = hospitalId; }

    public int getBloodGroupId() { return bloodGroupId; }
    public void setBloodGroupId(int bloodGroupId) { this.bloodGroupId = bloodGroupId; }

    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public String getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(String urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getBloodGroupName() { return bloodGroupName; }
    public void setBloodGroupName(String bloodGroupName) { this.bloodGroupName = bloodGroupName; }

    @Override
    public String toString() {
        return "BloodRequest{id=" + requestId + ", hospital='" + hospitalName + "', blood='" + bloodGroupName + "', urgency='" + urgencyLevel + "'}";
    }
}
