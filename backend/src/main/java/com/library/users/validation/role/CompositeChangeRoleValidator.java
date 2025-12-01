package com.library.users.validation.role;

import com.library.common.validation.CompositeValidator;
import com.library.users.dto.ChangeRoleRequest;

public class CompositeChangeRoleValidator extends CompositeValidator<ChangeRoleRequest> {
    public CompositeChangeRoleValidator(long adminId, long targetUserId) {
        this.add(new SelfRoleChangeValidator(adminId, targetUserId))
                .add(new RoleFormatValidator());
    }
}