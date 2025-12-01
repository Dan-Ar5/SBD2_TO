package com.library.users.validation.admin;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.AdminCreateUserRequest;
import com.library.users.repository.IUserRepository;

public class AdminUserUniqueValidator implements Validator<AdminCreateUserRequest> {
    private final IUserRepository userRepo;

    public AdminUserUniqueValidator(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void validate(AdminCreateUserRequest req) {
        if (userRepo.existsByEmail(req.email)) {
            throw new BadRequestException("El correo ya está registrado.");
        }
        if (userRepo.existsByDni(req.dni)) {
            throw new BadRequestException("El DNI ya está registrado.");
        }
    }
}