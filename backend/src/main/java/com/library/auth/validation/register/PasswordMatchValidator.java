package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;

public class PasswordMatchValidator implements Validator<RegisterRequest> {
    @Override
    public void validate(RegisterRequest req) {
        if (req.password == null || !req.password.equals(req.confirmPassword)) {
            throw new ValidationException("Las contraseñas no coinciden.");
        }
    }
}