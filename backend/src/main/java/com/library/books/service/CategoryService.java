package com.library.books.service;

import java.util.List;
import java.util.stream.Collectors;

import com.library.books.dto.category.CategoryFilterRequest;
import com.library.books.dto.category.CategoryRequest;
import com.library.books.dto.category.CategoryResponse;
import com.library.books.model.Category;
import com.library.books.repository.category.ICategoryRepository;
import com.library.books.validation.category.CategoryDeletionValidator;
import com.library.books.validation.category.CompositeCreateCategoryValidator;
import com.library.books.validation.category.CompositeUpdateCategoryValidator;
import com.library.common.dto.PaginatedResponse;
import com.library.common.exception.ResourceNotFoundException;

public class CategoryService {
    private final ICategoryRepository categoryRepo;

    public CategoryService(ICategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    public PaginatedResponse<CategoryResponse> getAllCategories(CategoryFilterRequest req) {
        List<Category> categories = categoryRepo.findAll(
                req.getOffset(), req.size, req.sortBy, req.sortDir, req.search
        );
        long total = categoryRepo.countAll(req.search);

        List<CategoryResponse> responses = categories.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(responses, req.page, req.size, total, req.sortBy, req.sortDir);
    }

    public CategoryResponse getCategoryById(long id) {
        Category category = categoryRepo.findById(id);
        if (category == null) {
            throw new ResourceNotFoundException("Categoría no encontrada.");
        }
        return mapToResponse(category);
    }

    public void createCategory(CategoryRequest req) {
        new CompositeCreateCategoryValidator(categoryRepo).validate(req);

        Category category = new Category();
        category.setName(req.name.trim());
        category.setDescription(req.description);

        categoryRepo.save(category);
    }

    public void updateCategory(long id, CategoryRequest req) {
        Category category = categoryRepo.findById(id);
        if (category == null) {
            throw new ResourceNotFoundException("Categoría no encontrada.");
        }

        new CompositeUpdateCategoryValidator(categoryRepo, id).validate(req);

        category.setName(req.name.trim());
        category.setDescription(req.description);

        categoryRepo.update(category);
    }

    public void deleteCategory(long id) {
        if (!categoryRepo.existsById(id)) {
            throw new ResourceNotFoundException("Categoría no encontrada.");
        }

        new CategoryDeletionValidator(categoryRepo).validate(id);

        categoryRepo.delete(id);
    }

    private CategoryResponse mapToResponse(Category c) {
        CategoryResponse res = new CategoryResponse();
        res.categoryId = c.getCategoryId();
        res.name = c.getName();
        res.description = c.getDescription();
        return res;
    }
}