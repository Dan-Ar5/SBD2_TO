package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.repository.IUserRepository;

public class EmailUniqueValidator implements Validator<RegisterRequest> {
    private final IUserRepository userRepo;

    public EmailUniqueValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(RegisterRequest req) {
        if (userRepo.existsByEmail(req.email)) {
            throw new ValidationException("El correo electrónico ya está registrado.");
        }
    }
}