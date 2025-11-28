package com.library.auth.validation.profile;

import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.model.User;
import com.library.users.repository.IUserRepository;

public class UniqueDniOnUpdateValidator implements Validator<UpdateProfileRequest> {
    private final IUserRepository userRepo;
    private final long currentUserId;

    public UniqueDniOnUpdateValidator(IUserRepository userRepo, long currentUserId) {
        this.userRepo = userRepo;
        this.currentUserId = currentUserId;
    }

    @Override
    public void validate(UpdateProfileRequest req) {
        if (req.dni == null)
            return;

        User existingUser = userRepo.findByDni(req.dni);

        if (existingUser != null && existingUser.getUserId() != currentUserId) {
            throw new ValidationException("El DNI ya está en uso por otro usuario.");
        }
    }
}
