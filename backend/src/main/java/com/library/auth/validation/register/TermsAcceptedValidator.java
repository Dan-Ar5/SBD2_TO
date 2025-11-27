package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;

public class TermsAcceptedValidator implements Validator<RegisterRequest> {
    @Override
    public void validate(RegisterRequest req) {
        if (!req.acceptedTerms) {
            throw new ValidationException("Debe aceptar los términos y condiciones.");
        }
    }
}