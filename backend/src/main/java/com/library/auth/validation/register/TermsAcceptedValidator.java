package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;

public class TermsAcceptedValidator implements RegistrationValidator {

    @Override
    public void validate(RegisterRequest req) {
        if (!req.acceptedTerms)
            throw new RuntimeException("Debe aceptar los términos y condiciones");
    }
}