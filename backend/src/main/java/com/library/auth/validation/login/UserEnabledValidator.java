package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.model.User;
import com.library.users.repository.IUserRepository;

public class UserEnabledValidator implements Validator<LoginRequest> {
    private final IUserRepository userRepo;

    public UserEnabledValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(LoginRequest req) {
        User user = userRepo.findByEmail(req.email);
        if (user != null && !user.isEnabled()) {
            throw new ValidationException("La cuenta no está activada. Revise su correo.");
        }
        if (user != null && user.isSuspended()) {
            throw new ValidationException("La cuenta ha sido suspendida.");
        }
    }
}