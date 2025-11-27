package com.library.notifications.dto;

public class NotificationResponse {
    public long notificationId;
    public Long userId;
    public String type;
    public String title;
    public String message;
    public boolean isRead;
    public String sentAt;
}