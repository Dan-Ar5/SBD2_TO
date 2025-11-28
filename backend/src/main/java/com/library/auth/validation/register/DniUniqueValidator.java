package com.library.auth.validation.register;

import com.library.auth.dto.register.RegisterRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.repository.IUserRepository;

public class DniUniqueValidator implements Validator<RegisterRequest> {
    private final IUserRepository userRepo;

    public DniUniqueValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(RegisterRequest req) {
        if (userRepo.existsByDni(req.dni)) {
            throw new ValidationException("El DNI ya está registrado.");
        }
    }
}