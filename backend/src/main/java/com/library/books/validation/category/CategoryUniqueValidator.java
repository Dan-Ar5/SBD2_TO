package com.library.books.validation.category;

import com.library.books.dto.category.CategoryRequest;
import com.library.books.repository.category.ICategoryRepository;
import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;

public class CategoryUniqueValidator implements Validator<CategoryRequest> {
    private final ICategoryRepository categoryRepo;

    public CategoryUniqueValidator(ICategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    @Override
    public void validate(CategoryRequest req) {
        if (categoryRepo.existsByName(req.name.trim())) {
            throw new BadRequestException("Ya existe una categoría con el nombre: " + req.name);
        }
    }
}