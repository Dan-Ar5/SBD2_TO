package com.library.loans.model;

import java.time.LocalDateTime;

public class Suspension {
    private long suspensionId;
    private long userId;
    private long adminId;
    private String reason;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean isActive;

    // Getters y setters
    public long getSuspensionId() { return suspensionId; }
    public void setSuspensionId(long suspensionId) { this.suspensionId = suspensionId; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getAdminId() { return adminId; }
    public void setAdminId(long adminId) { this.adminId = adminId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
