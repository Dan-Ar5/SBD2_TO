package com.library.loans.dto;

import java.time.LocalDateTime;

import com.library.loans.model.LoanStatus;

public class LoanDTO {
    public Long loanId;
    public String bookTitle;
    public LocalDateTime checkoutDate;
    public LocalDateTime dueDate;
    public LocalDateTime returnDate;
    public LoanStatus status;
}