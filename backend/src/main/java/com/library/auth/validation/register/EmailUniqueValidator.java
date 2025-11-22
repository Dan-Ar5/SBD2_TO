package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.users.repository.UserRepository;

public class EmailUniqueValidator implements RegistrationValidator {

    private final UserRepository userRepo = new UserRepository();

    @Override
    public void validate(RegisterRequest req) {
        if (userRepo.existsByEmail(req.email)) {
            throw new RuntimeException("El correo ya está registrado");
        }
    }
}
