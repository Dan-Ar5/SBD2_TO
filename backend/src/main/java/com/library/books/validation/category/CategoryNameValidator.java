package com.library.books.validation.category;

import com.library.books.dto.category.CategoryRequest;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class CategoryNameValidator implements Validator<CategoryRequest> {
    @Override
    public void validate(CategoryRequest req) {
        if (req.name == null || req.name.trim().length() < 3) {
            throw new BadRequestException("El nombre de la categoría debe tener al menos 3 caracteres.");
        }

        if (req.name.length() > 100) {
            throw new BadRequestException("El nombre de la categoría no puede exceder los 100 caracteres.");
        }
    }
}