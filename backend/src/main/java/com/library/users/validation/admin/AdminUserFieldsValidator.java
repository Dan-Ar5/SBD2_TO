package com.library.users.validation.admin;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.AdminCreateUserRequest;

public class AdminUserFieldsValidator implements Validator<AdminCreateUserRequest> {
    @Override
    public void validate(AdminCreateUserRequest req) {
        if (req.firstName == null || req.firstName.isBlank())
            throw new BadRequestException("El nombre es obligatorio.");
        if (req.lastName == null || req.lastName.isBlank())
            throw new BadRequestException("El apellido es obligatorio.");
        if (req.dni == null || req.dni.isBlank())
            throw new BadRequestException("El DNI es obligatorio.");
        if (req.email == null || req.email.isBlank())
            throw new BadRequestException("El email es obligatorio.");
    }
}