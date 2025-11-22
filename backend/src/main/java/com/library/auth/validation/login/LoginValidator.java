package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;

public interface LoginValidator {
    void validate(LoginRequest req);
}