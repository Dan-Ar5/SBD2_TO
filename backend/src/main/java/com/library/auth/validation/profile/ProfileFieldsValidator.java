package com.library.auth.validation.profile;

import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class ProfileFieldsValidator implements Validator<UpdateProfileRequest> {

    @Override
    public void validate(UpdateProfileRequest req) {

        if (req.firstName != null && req.firstName.trim().isEmpty()) {
            throw new BadRequestException("El nombre no puede quedar vacío.");
        }

        if (req.lastName != null && req.lastName.trim().isEmpty()) {
            throw new BadRequestException("El apellido no puede quedar vacío.");
        }

        if (req.dni != null && req.dni.trim().isEmpty()) {
            throw new BadRequestException("El DNI no puede quedar vacío.");
        }

        if (req.email != null && req.email.trim().isEmpty()) {
            throw new BadRequestException("El email no puede quedar vacío.");
        }
    }
}