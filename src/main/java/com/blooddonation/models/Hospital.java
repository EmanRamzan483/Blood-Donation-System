package com.blooddonation.models;

/**
 * Hospital model - Subclass of User.
 */
public class Hospital {
    private int hospitalId;
    private int userId;
    private int locationId;
    private String hospitalName;
    private String contactNo;

    // Joined fields for display
    private String userEmail;
    private String userAddress;
    private String city;
    private String area;

    public Hospital() {}

    public Hospital(int hospitalId, int userId, int locationId, String hospitalName, String contactNo) {
        this.hospitalId = hospitalId;
        this.userId = userId;
        this.locationId = locationId;
        this.hospitalName = hospitalName;
        this.contactNo = contactNo;
    }

    public int getHospitalId() { return hospitalId; }
    public void setHospitalId(int hospitalId) { this.hospitalId = hospitalId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getLocationId() { return locationId; }
    public void setLocationId(int locationId) { this.locationId = locationId; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserAddress() { return userAddress; }
    public void setUserAddress(String userAddress) { this.userAddress = userAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    @Override
    public String toString() { return hospitalName; }
}
