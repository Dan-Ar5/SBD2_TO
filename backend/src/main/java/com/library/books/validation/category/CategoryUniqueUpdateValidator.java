package com.library.books.validation.category;

import com.library.books.dto.category.CategoryRequest;
import com.library.books.repository.category.ICategoryRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class CategoryUniqueUpdateValidator implements Validator<CategoryRequest> {
    private final ICategoryRepository categoryRepo;
    private final Long currentId;

    public CategoryUniqueUpdateValidator(ICategoryRepository categoryRepo, Long currentId) {
        this.categoryRepo = categoryRepo;
        this.currentId = currentId;
    }

    @Override
    public void validate(CategoryRequest req) {
        if (categoryRepo.existsByNameAndIdNot(req.name.trim(), currentId)) {
            throw new BadRequestException("El nombre '" + req.name + "' ya está en uso por otra categoría.");
        }
    }
}