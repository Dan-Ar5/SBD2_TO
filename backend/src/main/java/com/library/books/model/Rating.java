package com.library.books.model;

public class Rating {
    long ratingId;
    long userId;
    long bookId;
    int rating;
    String review;
    // Constructors, getters, and setters
    public Rating() {
    }
    public long getRatingId() {
        return ratingId;
    }
    public void setRatingId(long ratingId) {
        this.ratingId = ratingId;
    }
    public long getUserId() {
        return userId;
    }
    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getBookId() {
        return bookId;
    }
    public void setBookId(long bookId) {
        this.bookId = bookId;
    }
    public int getRating() {
        return rating;
    }
    public void setRating(int rating) {
        this.rating = rating;
    }
    public String getReview() {
        return review;
    }
    public void setReview(String review) {
        this.review = review;
    }
    

}
