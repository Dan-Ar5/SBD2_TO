package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;

public class MandatoryFieldsValidator implements Validator<RegisterRequest> {
    @Override
    public void validate(RegisterRequest req) {
        if (req.firstName == null || req.firstName.trim().isEmpty()) {
            throw new ValidationException("El nombre es obligatorio.");
        }
        if (req.lastName == null || req.lastName.trim().isEmpty()) {
            throw new ValidationException("El apellido es obligatorio.");
        }
        if (req.email == null || req.email.trim().isEmpty()) {
            throw new ValidationException("El email es obligatorio.");
        }
        if (req.dni == null || req.dni.trim().isEmpty()) {
            throw new ValidationException("El DNI es obligatorio.");
        }
        if (req.password == null || req.password.trim().isEmpty()) {
            throw new ValidationException("La contraseña es obligatoria.");
        }
        if (req.confirmPassword == null || req.confirmPassword.trim().isEmpty()) {
            throw new ValidationException("La confirmación de contraseña es obligatoria.");
        }
    }
}