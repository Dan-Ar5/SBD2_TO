package com.library.users.validation.role;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.ChangeRoleRequest;

public class SelfRoleChangeValidator implements Validator<ChangeRoleRequest> {
    private final long adminId;
    private final long targetUserId;

    public SelfRoleChangeValidator(long adminId, long targetUserId) {
        this.adminId = adminId;
        this.targetUserId = targetUserId;
    }

    @Override
    public void validate(ChangeRoleRequest req) {
        if (adminId == targetUserId) {
            throw new BadRequestException("No puedes cambiar tu propio rol.");
        }
    }
}