package com.library.users.validation.status;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.ChangeStatusRequest;

public class SelfStatusChangeValidator implements Validator<ChangeStatusRequest> {
    private final long adminId;
    private final long targetUserId;

    public SelfStatusChangeValidator(long adminId, long targetUserId) {
        this.adminId = adminId;
        this.targetUserId = targetUserId;
    }

    @Override
    public void validate(ChangeStatusRequest req) {
        if (adminId == targetUserId) {
            throw new BadRequestException("No puedes cambiar el estado de tu propia cuenta.");
        }
    }
}