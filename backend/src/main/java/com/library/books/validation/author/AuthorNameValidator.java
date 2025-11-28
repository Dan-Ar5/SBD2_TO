package com.library.books.validation.author;

import com.library.books.dto.author.AuthorRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class AuthorNameValidator implements Validator<AuthorRequest> {
    @Override
    public void validate(AuthorRequest req) {
        if (req.firstName == null || req.firstName.trim().isEmpty()) {
            throw new BadRequestException("El nombre del autor es obligatorio.");
        }
        if (req.lastName == null || req.lastName.trim().isEmpty()) {
            throw new BadRequestException("El apellido del autor es obligatorio.");
        }
        if (req.firstName.length() < 2 || req.lastName.length() < 2) {
            throw new BadRequestException("El nombre y apellido deben tener al menos 2 caracteres.");
        }
    }
}