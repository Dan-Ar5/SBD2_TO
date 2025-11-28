package com.library.books.dto.book;

import java.util.List;

public class BookResponse {
    public Long bookId;
    public String title;
    public List<String> authors;
    public String publisher;
    public Integer publicationYear;
    public String isbn;
    public Long categoryId;
    public String categoryName;
    public String coverImage;
    public String description;
    public int stock;
    public int availableStock;
    public String status;
    public String createdAt;
}