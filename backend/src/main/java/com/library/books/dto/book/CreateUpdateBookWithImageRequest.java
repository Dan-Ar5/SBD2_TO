package com.library.books.dto.book;

public class CreateUpdateBookWithImageRequest {
    public String title;
    public String author;
    public String publisher;
    public int publicationYear;
    public String isbn;
    public long categoryId;
    public String coverImage;
    public String coverImageFileName; 
    public String description;
    public boolean removeCoverImage;
}