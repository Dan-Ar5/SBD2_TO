package com.library.auth.validation.password;

import com.library.auth.dto.password.ChangePasswordRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;

public class NewPasswordMatchValidator implements Validator<ChangePasswordRequest> {
    @Override
    public void validate(ChangePasswordRequest req) {
        if (!req.newPassword.equals(req.confirmNewPassword)) {
            throw new ValidationException("Las contraseñas no coinciden.");
        }
    }
}