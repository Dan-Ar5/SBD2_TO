package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;

public class PasswordMatchValidator implements RegistrationValidator {

    @Override
    public void validate(RegisterRequest req) {
        if (!req.password.equals(req.confirmPassword))
            throw new RuntimeException("Las contraseñas no coinciden");
    }
}