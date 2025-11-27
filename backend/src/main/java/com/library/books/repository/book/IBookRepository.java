package com.library.books.repository.book;

import java.util.List;

import com.library.books.model.Author;
import com.library.books.model.Book;
import com.library.common.repository.CrudRepository;

public interface IBookRepository extends CrudRepository<Book, Long> {
    public List<Author> getAuthorsByBookId(Long bookId);
    public List<Book> filter(String title, String author, Long categoryId);
}
