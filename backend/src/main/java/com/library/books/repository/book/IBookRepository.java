package com.library.books.repository.book;

import java.util.List;

import com.library.books.dto.book.BookAuthorRequest;
import com.library.books.model.Book;
import com.library.common.repository.CrudRepository;

public interface IBookRepository extends CrudRepository<Book, Long> {
    boolean existsByIsbn(String isbn);

    void save(Book book, List<BookAuthorRequest> authors);

    void update(Book book, List<BookAuthorRequest> authors);

    boolean existsByIsbnAndIdNot(String isbn, Long bookId);
}