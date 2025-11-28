package com.library.auth.validation.password;

import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class ResetPasswordMatchValidator implements Validator<ResetPasswordConfirmRequest> {

    @Override
    public void validate(ResetPasswordConfirmRequest req) {
        if (req.newPassword == null || !req.newPassword.equals(req.confirmNewPassword)) {
            throw new BadRequestException("Las contraseñas no coinciden.");
        }
    }
}