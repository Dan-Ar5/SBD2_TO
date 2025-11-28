package com.library.books.repository.author;

import com.library.books.model.Author;
import com.library.common.repository.CrudRepository;

public interface IAuthorRepository extends CrudRepository<Author, Long> {
    boolean existsByName(String firstName, String lastName);

    boolean existsByNameAndIdNot(String firstName, String lastName, Long id);

    boolean hasBooks(Long authorId);
}