package com.library.books.dto.book;

import java.util.List;

public class BookRequest {
    public String title;
    public String publisher;
    public Integer publicationYear;
    public String isbn;
    public Long categoryId;
    public String description;
    public Integer stock;
    public List<BookAuthorRequest> authors;
    public String coverImage;
}