package com.library.users.validation.role;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.ChangeRoleRequest;
import com.library.users.model.Role;

public class RoleFormatValidator implements Validator<ChangeRoleRequest> {
    @Override
    public void validate(ChangeRoleRequest req) {
        try {
            Role.valueOf(req.role.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BadRequestException("Rol inválido. Valores permitidos: ADMIN, USER.");
        }
    }
}