package com.library.users.dto;

import com.library.common.dto.PaginationRequest;

public class UserFilterRequest extends PaginationRequest {
    public String search;
    public String role;
    public Boolean enabled;
}