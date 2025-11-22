package com.library.auth.validation.register;

import java.util.ArrayList;
import java.util.List;

import com.library.auth.dto.register.RegisterRequest;

public class CompositeRegistrationValidator implements RegistrationValidator {
    private final List<RegistrationValidator> validators = new ArrayList<>();

    public CompositeRegistrationValidator add(RegistrationValidator validator) {
        validators.add(validator);
        return this;
    }

    @Override
    public void validate(RegisterRequest req) {
        for (RegistrationValidator validator : validators) {
            validator.validate(req);
        }
    }
}
