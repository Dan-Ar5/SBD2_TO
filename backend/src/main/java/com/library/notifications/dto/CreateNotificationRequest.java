package com.library.notifications.dto;

public class CreateNotificationRequest {
    public Long userId; // null para notificaciones generales
    public String type; // 'devolucion', 'nuevo_libro', 'mantenimiento'
    public String title;
    public String message;
    public boolean sendEmail = true; // por defecto enviar email
}