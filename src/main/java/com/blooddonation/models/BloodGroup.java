package com.blooddonation.models;

/**
 * BloodGroup model.
 */
public class BloodGroup {
    private int bloodGroupId;
    private String bloodGroupName;

    public BloodGroup() {}

    public BloodGroup(int bloodGroupId, String bloodGroupName) {
        this.bloodGroupId = bloodGroupId;
        this.bloodGroupName = bloodGroupName;
    }

    public int getBloodGroupId() { return bloodGroupId; }
    public void setBloodGroupId(int bloodGroupId) { this.bloodGroupId = bloodGroupId; }

    public String getBloodGroupName() { return bloodGroupName; }
    public void setBloodGroupName(String bloodGroupName) { this.bloodGroupName = bloodGroupName; }

    @Override
    public String toString() { return bloodGroupName; }
}
