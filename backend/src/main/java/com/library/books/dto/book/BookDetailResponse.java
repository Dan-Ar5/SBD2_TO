package com.library.books.dto.book;

import com.library.books.model.Author;
import com.library.books.model.Rating;

import java.util.List;
public class BookDetailResponse {
    public long bookId;
    public String title;
    public String author;
    public String publisher;
    public int publicationYear;
    public String isbn;
    public long categoryId;
    public String coverImage;
    public String description;
    public String createdAt;
    public String updatedAt;
    public List<Author> authors; 
    public boolean isAvailable;
    public List<Rating> ratings;
}