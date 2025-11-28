package com.library.auth.validation.password;

import java.util.regex.Pattern;
import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class ResetPasswordComplexityValidator implements Validator<ResetPasswordConfirmRequest> {
    private static final String PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
    private static final Pattern regex = Pattern.compile(PATTERN);

    @Override
    public void validate(ResetPasswordConfirmRequest req) {
        if (req.newPassword == null || !regex.matcher(req.newPassword).matches()) {
            throw new BadRequestException(
                    "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula, un número y un carácter especial.");
        }
    }
}