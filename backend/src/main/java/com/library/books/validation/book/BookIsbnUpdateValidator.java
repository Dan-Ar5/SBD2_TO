package com.library.books.validation.book;

import com.library.books.dto.book.BookRequest;
import com.library.books.repository.book.IBookRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class BookIsbnUpdateValidator implements Validator<BookRequest> {

    private final IBookRepository bookRepo;
    private final Long currentBookId;

    public BookIsbnUpdateValidator(IBookRepository bookRepo, Long currentBookId) {
        this.bookRepo = bookRepo;
        this.currentBookId = currentBookId;
    }

    @Override
    public void validate(BookRequest req) {
        if (req.isbn != null && !req.isbn.trim().isEmpty()) {
            if (bookRepo.existsByIsbnAndIdNot(req.isbn.trim(), currentBookId)) {
                throw new BadRequestException("El ISBN '" + req.isbn + "' ya está registrado en otro libro.");
            }
        }
    }
}