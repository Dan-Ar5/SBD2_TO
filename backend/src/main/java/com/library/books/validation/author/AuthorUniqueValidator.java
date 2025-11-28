package com.library.books.validation.author;

import com.library.books.dto.author.AuthorRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class AuthorUniqueValidator implements Validator<AuthorRequest> {

    private final IAuthorRepository authorRepo;

    public AuthorUniqueValidator(IAuthorRepository authorRepo) {
        this.authorRepo = authorRepo;
    }

    @Override
    public void validate(AuthorRequest req) {
        if (authorRepo.existsByName(req.firstName.trim(), req.lastName.trim())) {
            throw new BadRequestException("Ya existe un autor con ese nombre y apellido.");
        }
    }
}