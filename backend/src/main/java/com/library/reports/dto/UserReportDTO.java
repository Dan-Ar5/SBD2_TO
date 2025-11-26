package com.library.reports.dto;

public class UserReportDTO {
    private long userId;
    private String fullName;
    private long loansCount;

    public UserReportDTO(long userId, String fullName, long loansCount) {
        this.userId = userId;
        this.fullName = fullName;
        this.loansCount = loansCount;
    }

    public long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public long getLoansCount() { return loansCount; }
}
