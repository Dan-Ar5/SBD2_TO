package com.library.books.validation.author;

import com.library.books.dto.author.AuthorRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class AuthorUniqueUpdateValidator implements Validator<AuthorRequest> {

    private final IAuthorRepository authorRepo;
    private final Long currentId;

    public AuthorUniqueUpdateValidator(IAuthorRepository authorRepo, Long currentId) {
        this.authorRepo = authorRepo;
        this.currentId = currentId;
    }

    @Override
    public void validate(AuthorRequest req) {
        if (authorRepo.existsByNameAndIdNot(req.firstName.trim(), req.lastName.trim(), currentId)) {
            throw new BadRequestException("Ya existe otro autor con ese nombre y apellido.");
        }
    }
}