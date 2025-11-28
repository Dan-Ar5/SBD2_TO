package com.library.auth.validation.register;

import com.library.common.validation.CompositeValidator;
import com.library.auth.dto.register.RegisterRequest;
import com.library.users.repository.IUserRepository;

public class CompositeRegistrationValidator extends CompositeValidator<RegisterRequest> {

    public CompositeRegistrationValidator(IUserRepository userRepo) {
        this.add(new TermsAcceptedValidator())
                .add(new MandatoryFieldsValidator())
                .add(new EmailFormatValidator())
                .add(new EmailUniqueValidator(userRepo))
                .add(new DniUniqueValidator(userRepo))
                .add(new PasswordComplexityValidator())
                .add(new PasswordMatchValidator());
    }
}