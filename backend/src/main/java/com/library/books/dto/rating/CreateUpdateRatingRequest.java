package com.library.books.dto.rating;

public class CreateUpdateRatingRequest {
    public long userId;
    public long bookId;
    public int rating;
    public String review;
}