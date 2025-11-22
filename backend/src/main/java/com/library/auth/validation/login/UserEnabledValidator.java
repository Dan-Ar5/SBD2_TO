package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.users.repository.UserRepository;
import com.library.users.model.User;

public class UserEnabledValidator implements LoginValidator {

    private final UserRepository repo = new UserRepository();

    @Override
    public void validate(LoginRequest req) {
        User user = repo.findByEmail(req.email);

        if (!user.isEnabled())
            throw new RuntimeException("Debe activar su cuenta.");
    }
}