package com.library.auth.validation.activate;

import com.library.users.model.User;
import com.library.users.repository.UserRepository;

public class UserExistsValidator implements ActivationValidator {

    private final UserRepository repo = new UserRepository();

    @Override
    public void validate(long userId) {
        User u = repo.findById(userId);
        if (u == null)
            throw new RuntimeException("Usuario no encontrado");
    }
}