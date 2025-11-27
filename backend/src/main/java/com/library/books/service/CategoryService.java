package com.library.books.service;

import java.util.List;

import com.library.books.dto.category.CategoryResponse;
import com.library.books.dto.category.CreateUpdateCategoryRequest;
import com.library.books.dto.category.FilterCategoryRequest;
import com.library.books.model.Category;
import com.library.books.repository.category.CategoryRepository;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;

public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void createCategory(CreateUpdateCategoryRequest request) {
        Category category = new Category();
        category.setName(request.name);
        category.setDescription(request.description);
        categoryRepository.save(category);
    }
    
    public void updateCategory(long categoryId, CreateUpdateCategoryRequest request) {
        Category category = categoryRepository.findById(categoryId);
        if (category != null) {
            category.setName(request.name);
            category.setDescription(request.description);
            categoryRepository.update(category);
        }
    }

    public void deleteCategory(long categoryId) {
        categoryRepository.delete(categoryId);
    }

    public List<CategoryResponse> filterCategories(FilterCategoryRequest request) {
        List<Category> categoriesList = categoryRepository.filter(request.name, request.description);
        return categoriesList.stream().map(category -> {
            CategoryResponse response = new CategoryResponse();
            response.categoryId = category.getCategoryId();
            response.name = category.getName();
            response.description = category.getDescription();
            return response;
        }).toList();
    }

    public CategoryResponse getCategoryById(long categoryId) {
        Category category = categoryRepository.findById(categoryId);
        if (category != null) {
            CategoryResponse response = new CategoryResponse();
            response.categoryId = category.getCategoryId();
            response.name = category.getName();
            response.description = category.getDescription();
            return response;
        }
        return null;
    }

    public PaginatedResponse<CategoryResponse> getAllCategories(PaginationRequest paginationRequest) {
        // Obtener categorías paginadas
        List<Category> categoriesList = categoryRepository.findAll(
            paginationRequest.getOffset(), 
            paginationRequest.size, 
            paginationRequest.sortBy, 
            paginationRequest.sortDir
        );
        
        // Convertir a DTO
        List<CategoryResponse> categoriesResponse = categoriesList.stream().map(category -> {
            CategoryResponse response = new CategoryResponse();
            response.categoryId = category.getCategoryId();
            response.name = category.getName();
            response.description = category.getDescription();
            return response;
        }).toList();
        
        // Obtener total de elementos
        long totalElements = categoryRepository.countAll();
        
        return new PaginatedResponse<>(
            categoriesResponse, 
            paginationRequest.page, 
            paginationRequest.size, 
            totalElements, 
            paginationRequest.sortBy, 
            paginationRequest.sortDir
        );
    }
}
