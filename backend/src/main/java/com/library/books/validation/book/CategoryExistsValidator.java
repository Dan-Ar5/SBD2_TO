package com.library.books.validation.book;

import com.library.books.dto.book.BookRequest;
import com.library.books.repository.category.ICategoryRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class CategoryExistsValidator implements Validator<BookRequest> {
    private final ICategoryRepository categoryRepo;

    public CategoryExistsValidator(ICategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    @Override
    public void validate(BookRequest req) {
        if (req.categoryId != null && !categoryRepo.existsById(req.categoryId)) {
            throw new BadRequestException("La categoría seleccionada no existe.");
        }
    }
}