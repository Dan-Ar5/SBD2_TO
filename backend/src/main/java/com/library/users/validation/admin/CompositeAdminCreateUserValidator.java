package com.library.users.validation.admin;

import com.library.common.validation.CompositeValidator;
import com.library.users.dto.AdminCreateUserRequest;
import com.library.users.repository.IUserRepository;

public class CompositeAdminCreateUserValidator extends CompositeValidator<AdminCreateUserRequest> {
    public CompositeAdminCreateUserValidator(IUserRepository userRepo) {
        this.add(new AdminUserFieldsValidator())
                .add(new AdminUserUniqueValidator(userRepo));
    }
}