package com.library.users.validation.status;

import com.library.common.validation.CompositeValidator;
import com.library.users.dto.ChangeStatusRequest;

public class CompositeChangeStatusValidator extends CompositeValidator<ChangeStatusRequest> {
    public CompositeChangeStatusValidator(long adminId, long targetUserId) {
        this.add(new SelfStatusChangeValidator(adminId, targetUserId))
                .add(new SuspensionReasonValidator())
                .add(new SuspensionDateValidator());
    }
}