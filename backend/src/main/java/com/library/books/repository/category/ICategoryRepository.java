package com.library.books.repository.category;

import java.util.List;

import com.library.books.model.Category;
import com.library.common.repository.CrudRepository;

public interface ICategoryRepository extends CrudRepository<Category, Long> {
    public long countAll();
    public List<Category> filter(String name, String description);
}
