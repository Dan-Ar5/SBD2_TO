package com.library.reports.dto;

public class UserReportDTO {
    private String firstName;
    private String lastName;
    private long totalLoans;

    public UserReportDTO(String firstName, String lastName, long totalLoans) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.totalLoans = totalLoans;
    }

    // Getters y setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public long getTotalLoans() { return totalLoans; }
    public void setTotalLoans(long totalLoans) { this.totalLoans = totalLoans; }
}
