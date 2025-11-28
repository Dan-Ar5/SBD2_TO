package com.library.users.dto;

import java.util.List;
import com.library.loans.dto.LoanDTO;

public class UserHistoryResponse {
    public UserResponse user;
    public List<LoanDTO> loans;
    public List<SuspensionDTO> suspensions;
}