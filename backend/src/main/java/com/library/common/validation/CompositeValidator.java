package com.library.common.validation;

import java.util.ArrayList;
import java.util.List;

public class CompositeValidator<T> implements Validator<T> {
    private final List<Validator<T>> validators = new ArrayList<>();

    public CompositeValidator<T> add(Validator<T> validator) {
        validators.add(validator);
        return this;
    }

    @Override
    public void validate(T request) {
        for (Validator<T> validator : validators) {
            validator.validate(request);
        }
    }
}