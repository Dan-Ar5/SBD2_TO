package com.library.books.validation.book;

import com.library.books.dto.book.BookRequest;
import com.library.books.repository.book.IBookRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class BookIsbnValidator implements Validator<BookRequest> {
    private final IBookRepository bookRepo;

    public BookIsbnValidator(IBookRepository bookRepo) {
        this.bookRepo = bookRepo;
    }

    @Override
    public void validate(BookRequest req) {
        if (bookRepo.existsByIsbn(req.isbn.trim())) {
            throw new BadRequestException("Ya existe un libro registrado con el ISBN: " + req.isbn);
        }
    }
}