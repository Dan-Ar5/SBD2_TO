package com.library.users.validation.status;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.ChangeStatusRequest;

public class SuspensionReasonValidator implements Validator<ChangeStatusRequest> {
    @Override
    public void validate(ChangeStatusRequest req) {
        if (Boolean.TRUE.equals(req.suspended)) {
            if (req.reason == null || req.reason.trim().length() < 5) {
                throw new BadRequestException(
                        "Debe proporcionar una razón válida para la suspensión (mín. 5 caracteres).");
            }
        }
    }
}