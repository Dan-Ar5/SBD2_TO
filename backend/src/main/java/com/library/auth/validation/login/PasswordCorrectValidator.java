package com.library.auth.validation.login;

import com.library.auth.dto.login.LoginRequest;
import com.library.users.repository.UserRepository;
import com.library.users.model.User;
import com.library.common.security.PasswordEncoder;

public class PasswordCorrectValidator implements LoginValidator {

    private final UserRepository repo = new UserRepository();

    @Override
    public void validate(LoginRequest req) {
        User user = repo.findByEmail(req.email);

        if (!PasswordEncoder.checkPassword(req.password, user.getPassword()))
            throw new RuntimeException("Correo o contraseña incorrectos");
    }
}