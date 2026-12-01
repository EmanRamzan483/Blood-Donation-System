package com.blooddonation.models;

/**
 * Admin model - Subclass of User.
 */
public class Admin {
    private int adminId;
    private int userId;
    private String accessLevel;

    // Joined fields
    private String userName;
    private String userEmail;

    public Admin() {}

    public Admin(int adminId, int userId, String accessLevel) {
        this.adminId = adminId;
        this.userId = userId;
        this.accessLevel = accessLevel;
    }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    @Override
    public String toString() {
        return "Admin{id=" + adminId + ", name='" + userName + "', level='" + accessLevel + "'}";
    }
}
