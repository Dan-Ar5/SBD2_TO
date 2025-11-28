package com.library.auth.validation.profile;

import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.common.validation.Validator;
import com.library.common.exception.ValidationException;
import com.library.users.model.User;
import com.library.users.repository.IUserRepository;

public class UniqueEmailOnUpdateValidator implements Validator<UpdateProfileRequest> {
    private final IUserRepository userRepo;
    private final long currentUserId;

    public UniqueEmailOnUpdateValidator(IUserRepository userRepo, long currentUserId) {
        this.userRepo = userRepo;
        this.currentUserId = currentUserId;
    }

    @Override
    public void validate(UpdateProfileRequest req) {
        if (req.email == null)
            return;

        User existingUser = userRepo.findByEmail(req.email);

        if (existingUser != null && existingUser.getUserId() != currentUserId) {
            throw new ValidationException("El correo electrónico ya está en uso por otro usuario.");
        }
    }
}