package com.library.reports.dto;

public class UserReportDTO {
    private long userId;
    private String fullName;
    private int loansCount;

    public UserReportDTO(long userId, String fullName, int loansCount) {
        this.userId = userId;
        this.fullName = fullName;
        this.loansCount = loansCount;
    }

    public long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public int getLoansCount() {
        return loansCount;
    }
}
