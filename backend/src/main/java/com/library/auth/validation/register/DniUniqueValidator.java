package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.users.repository.UserRepository;

public class DniUniqueValidator implements RegistrationValidator {

    private final UserRepository repo = new UserRepository();

    @Override
    public void validate(RegisterRequest req) {
        if (repo.existsByDni(req.dni))
            throw new RuntimeException("El DNI ya está registrado");
    }
}