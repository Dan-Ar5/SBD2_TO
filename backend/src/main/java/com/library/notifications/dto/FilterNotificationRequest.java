package com.library.notifications.dto;

public class FilterNotificationRequest {
    public Long userId;
    public String type;
    public Boolean isRead; // null = todas, true = leídas, false = no leídas
}