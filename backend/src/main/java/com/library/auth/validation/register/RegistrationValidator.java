package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;

public interface RegistrationValidator {
    void validate(RegisterRequest req);
}