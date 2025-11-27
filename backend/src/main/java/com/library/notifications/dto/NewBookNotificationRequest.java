package com.library.notifications.dto;

public class NewBookNotificationRequest {
    public String bookTitle;
    public String bookAuthor;
    public String categoryName;
    public boolean notifyActiveUsers = true; // Por defecto notificar a usuarios activos
}