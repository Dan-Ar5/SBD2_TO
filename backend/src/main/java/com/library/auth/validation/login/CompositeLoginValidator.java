package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.common.validation.CompositeValidator;
import com.library.users.repository.IUserRepository;

public class CompositeLoginValidator extends CompositeValidator<LoginRequest> {

    public CompositeLoginValidator(IUserRepository userRepo) {
        this.add(new EmailExistsValidator(userRepo))
                .add(new UserEnabledValidator(userRepo))
                .add(new PasswordCorrectValidator(userRepo));
    }
}