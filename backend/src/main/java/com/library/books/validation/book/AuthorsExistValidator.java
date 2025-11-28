package com.library.books.validation.book;

import com.library.books.dto.book.BookAuthorRequest;
import com.library.books.dto.book.BookRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class AuthorsExistValidator implements Validator<BookRequest> {
    private final IAuthorRepository authorRepo;

    public AuthorsExistValidator(IAuthorRepository authorRepo) {
        this.authorRepo = authorRepo;
    }

    @Override
    public void validate(BookRequest req) {
        if (req.authors != null) {
            for (BookAuthorRequest auth : req.authors) {
                if (!authorRepo.existsById(auth.authorId)) {
                    throw new BadRequestException("El autor con ID " + auth.authorId + " no existe.");
                }
            }
        }
    }
}