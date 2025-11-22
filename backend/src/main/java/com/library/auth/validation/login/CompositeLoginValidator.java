package com.library.auth.validation.login;

import java.util.ArrayList;
import java.util.List;

import com.library.auth.dto.login.LoginRequest;

public class CompositeLoginValidator implements LoginValidator {

    private final List<LoginValidator> validators = new ArrayList<>();

    public CompositeLoginValidator add(LoginValidator v) {
        validators.add(v);
        return this;
    }

    @Override
    public void validate(LoginRequest req) {
        for (LoginValidator v : validators) {
            v.validate(req);
        }
    }
}