package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import java.util.regex.Pattern;

public class EmailFormatValidator implements Validator<RegisterRequest> {
    private static final String EMAIL_PATTERN = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    @Override
    public void validate(RegisterRequest req) {
        if (req.email != null && !pattern.matcher(req.email).matches()) {
            throw new ValidationException("El formato del correo electrónico no es válido.");
        }
    }
}