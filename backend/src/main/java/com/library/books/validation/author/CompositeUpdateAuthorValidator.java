package com.library.books.validation.author;

import com.library.books.dto.author.AuthorRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.common.validation.CompositeValidator;

public class CompositeUpdateAuthorValidator extends CompositeValidator<AuthorRequest> {
    public CompositeUpdateAuthorValidator(IAuthorRepository authorRepo, Long currentId) {
        this.add(new AuthorNameValidator())
                .add(new AuthorUniqueUpdateValidator(authorRepo, currentId));
    }
}