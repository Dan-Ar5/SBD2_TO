package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.repository.IUserRepository;

public class EmailExistsValidator implements Validator<LoginRequest> {
    private final IUserRepository userRepo;

    public EmailExistsValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(LoginRequest req) {
        if (!userRepo.existsByEmail(req.email)) {
            throw new ValidationException("Credenciales inválidas");
        }
    }
}