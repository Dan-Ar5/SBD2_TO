package com.library.auth.validation.password;

import com.library.auth.dto.password.ChangePasswordRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import java.util.regex.Pattern;

public class NewPasswordComplexityValidator implements Validator<ChangePasswordRequest> {
    private static final String PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
    private static final Pattern regex = Pattern.compile(PATTERN);

    @Override
    public void validate(ChangePasswordRequest req) {
        if (req.newPassword != null && !regex.matcher(req.newPassword).matches()) {
            throw new ValidationException("La nueva contraseña no cumple con los requisitos de seguridad.");
        }
    }
}