package com.library.users.model;

import java.time.LocalDateTime;

public class Suspension {
    private Long suspensionId;
    private Long userId;
    private Long adminId;
    private String reason;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean isActive;

    public Suspension() {}

    public Long getSuspensionId() {
        return suspensionId;
    }

    public void setSuspensionId(Long suspensionId) {
        this.suspensionId = suspensionId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}