package com.library.books.validation.category;

import com.library.books.repository.category.ICategoryRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class CategoryDeletionValidator implements Validator<Long> {
    private final ICategoryRepository categoryRepo;

    public CategoryDeletionValidator(ICategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    @Override
    public void validate(Long categoryId) {
        long booksCount = categoryRepo.countBooksByCategory(categoryId);
        if (booksCount > 0) {
            throw new BadRequestException("No se puede eliminar la categoría porque tiene " + booksCount
                    + " libros asociados. Mueva o elimine los libros primero.");
        }
    }
}