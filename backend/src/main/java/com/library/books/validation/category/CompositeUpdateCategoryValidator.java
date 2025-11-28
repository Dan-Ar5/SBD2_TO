package com.library.books.validation.category;

import com.library.books.dto.category.CategoryRequest;
import com.library.books.repository.category.ICategoryRepository;
import com.library.common.validation.CompositeValidator;

public class CompositeUpdateCategoryValidator extends CompositeValidator<CategoryRequest> {

    public CompositeUpdateCategoryValidator(ICategoryRepository categoryRepo, Long currentId) {
        this.add(new CategoryNameValidator())
                .add(new CategoryUniqueUpdateValidator(categoryRepo, currentId));
    }
}