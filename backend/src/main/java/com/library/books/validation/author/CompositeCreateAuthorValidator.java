package com.library.books.validation.author;

import com.library.books.dto.author.AuthorRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.common.validation.CompositeValidator;

public class CompositeCreateAuthorValidator extends CompositeValidator<AuthorRequest> {
    public CompositeCreateAuthorValidator(IAuthorRepository authorRepo) {
        this.add(new AuthorNameValidator())
                .add(new AuthorUniqueValidator(authorRepo));
    }
}