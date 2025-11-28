package com.library.books.repository.category;

import com.library.books.model.Category;
import com.library.common.repository.CrudRepository;

public interface ICategoryRepository extends CrudRepository<Category, Long> {
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    long countBooksByCategory(Long categoryId);
}