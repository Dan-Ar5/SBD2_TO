package com.library.books.validation.author;

import com.library.books.repository.author.IAuthorRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class AuthorDeletionValidator implements Validator<Long> {

    private final IAuthorRepository authorRepo;

    public AuthorDeletionValidator(IAuthorRepository authorRepo) {
        this.authorRepo = authorRepo;
    }

    @Override
    public void validate(Long authorId) {
        if (authorRepo.hasBooks(authorId)) {
            throw new BadRequestException(
                    "No se puede eliminar el autor porque tiene libros asociados en el catálogo.");
        }
    }
}