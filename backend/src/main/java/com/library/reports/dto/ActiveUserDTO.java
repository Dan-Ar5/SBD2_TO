package com.library.reports.dto;

public class ActiveUserDTO {
    private long userId;
    private String fullName;
    private long totalLoans;

    public ActiveUserDTO(long userId, String fullName, long totalLoans) {
        this.userId = userId;
        this.fullName = fullName;
        this.totalLoans = totalLoans;
    }

    public long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public long getTotalLoans() { return totalLoans; }
}
