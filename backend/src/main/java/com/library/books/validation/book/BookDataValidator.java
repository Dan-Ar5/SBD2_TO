package com.library.books.validation.book;

import com.library.books.dto.book.BookRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class BookDataValidator implements Validator<BookRequest> {
    @Override
    public void validate(BookRequest req) {
        if (req.title == null || req.title.trim().isEmpty()) {
            throw new BadRequestException("El título del libro es obligatorio.");
        }
        if (req.isbn == null || req.isbn.trim().isEmpty()) {
            throw new BadRequestException("El ISBN es obligatorio.");
        }
        if (req.categoryId == null) {
            throw new BadRequestException("La categoría es obligatoria.");
        }
        if (req.stock == null || req.stock < 0) {
            throw new BadRequestException("El stock no puede ser negativo.");
        }
        if (req.authors == null || req.authors.isEmpty()) {
            throw new BadRequestException("El libro debe tener al menos un autor asignado.");
        }
    }
}