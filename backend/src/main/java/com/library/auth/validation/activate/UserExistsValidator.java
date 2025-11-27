package com.library.auth.validation.activate;

import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.repository.IUserRepository;

public class UserExistsValidator implements Validator<Long> {
    private final IUserRepository userRepo;

    public UserExistsValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(Long userId) {
        if (!userRepo.existsById(userId)) {
            throw new ValidationException("Usuario no encontrado.");
        }
    }
}