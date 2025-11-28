package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.common.security.PasswordEncoder;
import com.library.users.model.User;
import com.library.users.repository.IUserRepository;

public class PasswordCorrectValidator implements Validator<LoginRequest> {
    private final IUserRepository userRepo;

    public PasswordCorrectValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(LoginRequest req) {
        User user = userRepo.findByEmail(req.email);
        if (user != null) {
            if (!PasswordEncoder.checkPassword(req.password, user.getPassword())) {
                throw new ValidationException("Credenciales inválidas");
            }
        }
    }
}