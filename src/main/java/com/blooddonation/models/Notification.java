package com.blooddonation.models;

import java.time.LocalDateTime;

/**
 * Notification model.
 */
public class Notification {
    private int notificationId;
    private int userId;
    private Integer requestId;
    private String message;
    private LocalDateTime dateSent;
    private boolean isRead;

    // Joined fields
    private String userName;

    public Notification() {}

    public Notification(int notificationId, int userId, Integer requestId, String message,
                        LocalDateTime dateSent, boolean isRead) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.requestId = requestId;
        this.message = message;
        this.dateSent = dateSent;
        this.isRead = isRead;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getDateSent() { return dateSent; }
    public void setDateSent(LocalDateTime dateSent) { this.dateSent = dateSent; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    @Override
    public String toString() {
        return "Notification{id=" + notificationId + ", userId=" + userId + ", read=" + isRead + "}";
    }
}
