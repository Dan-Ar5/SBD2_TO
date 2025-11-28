package com.library.books.validation.book;

import com.library.books.dto.book.BookRequest;
import com.library.books.repository.author.IAuthorRepository;
import com.library.books.repository.book.IBookRepository;
import com.library.books.repository.category.ICategoryRepository;
import com.library.common.validation.CompositeValidator;

public class CompositeCreateBookValidator extends CompositeValidator<BookRequest> {

    public CompositeCreateBookValidator(
            IBookRepository bookRepo,
            ICategoryRepository categoryRepo,
            IAuthorRepository authorRepo) {
        this.add(new BookDataValidator())
                .add(new BookIsbnValidator(bookRepo))
                .add(new CategoryExistsValidator(categoryRepo))
                .add(new AuthorsExistValidator(authorRepo));
    }
}