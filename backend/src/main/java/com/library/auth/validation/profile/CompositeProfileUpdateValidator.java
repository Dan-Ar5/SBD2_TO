package com.library.auth.validation.profile;

import com.library.common.validation.CompositeValidator;
import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.users.repository.IUserRepository;

public class CompositeProfileUpdateValidator extends CompositeValidator<UpdateProfileRequest> {

    public CompositeProfileUpdateValidator(IUserRepository userRepo, long currentUserId) {
        this.add(new ProfileFieldsValidator())
                .add(new UniqueEmailOnUpdateValidator(userRepo, currentUserId))
                .add(new UniqueDniOnUpdateValidator(userRepo, currentUserId));
    }
}