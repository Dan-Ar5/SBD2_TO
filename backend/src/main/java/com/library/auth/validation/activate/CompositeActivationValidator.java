package com.library.auth.validation.activate;

import com.library.common.validation.CompositeValidator;
import com.library.users.repository.IUserRepository;

public class CompositeActivationValidator extends CompositeValidator<Long> {

    public CompositeActivationValidator(IUserRepository userRepo) {
        this.add(new UserExistsValidator(userRepo))
                .add(new UserNotAlreadyEnabledValidator(userRepo));
    }
}