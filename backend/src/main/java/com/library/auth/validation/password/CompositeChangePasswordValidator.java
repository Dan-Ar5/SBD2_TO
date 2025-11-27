package com.library.auth.validation.password;

import com.library.common.validation.CompositeValidator;
import com.library.auth.dto.password.ChangePasswordRequest;

public class CompositeChangePasswordValidator extends CompositeValidator<ChangePasswordRequest> {
    public CompositeChangePasswordValidator() {
        this.add(new NewPasswordComplexityValidator())
                .add(new NewPasswordMatchValidator());
    }
}