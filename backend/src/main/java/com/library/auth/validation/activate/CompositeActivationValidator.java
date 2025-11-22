package com.library.auth.validation.activate;

import java.util.ArrayList;
import java.util.List;

public class CompositeActivationValidator implements ActivationValidator {
    private final List<ActivationValidator> validators = new ArrayList<>();

    public CompositeActivationValidator add(ActivationValidator validator) {
        validators.add(validator);
        return this;
    }

    @Override
    public void validate(long userId) {
        for (ActivationValidator validator : validators) {
            validator.validate(userId);
        }
    }
}
