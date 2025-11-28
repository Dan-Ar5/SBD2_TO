package com.library.auth.validation.activate;

import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.model.User;
import com.library.users.repository.IUserRepository;

public class UserNotAlreadyEnabledValidator implements Validator<Long> {
    private final IUserRepository userRepo;

    public UserNotAlreadyEnabledValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(Long userId) {
        User user = userRepo.findById(userId);
        if (user != null && user.isEnabled()) {
            throw new ValidationException("La cuenta ya está activa.");
        }
    }
}