package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;

public class PasswordLengthValidator implements RegistrationValidator {

    @Override
    public void validate(RegisterRequest req) {
        if (req.password == null || req.password.length() < 8)
            throw new RuntimeException("La contraseña debe tener al menos 8 caracteres");
    }
}