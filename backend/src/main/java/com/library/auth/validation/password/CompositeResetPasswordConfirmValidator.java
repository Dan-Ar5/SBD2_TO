package com.library.auth.validation.password;

import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.common.validation.CompositeValidator;

public class CompositeResetPasswordConfirmValidator extends CompositeValidator<ResetPasswordConfirmRequest> {

    public CompositeResetPasswordConfirmValidator() {
        this.add(new ResetPasswordComplexityValidator())
                .add(new ResetPasswordMatchValidator());
    }
}