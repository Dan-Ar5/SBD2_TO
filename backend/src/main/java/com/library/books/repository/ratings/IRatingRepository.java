package com.library.books.repository.ratings;

import java.util.List;

import com.library.books.model.Rating;
import com.library.common.repository.CrudRepository;

public interface IRatingRepository extends CrudRepository<Rating, Long> {
    public List<Rating> findByBookId(Long bookId);
    public List<Rating> findByUserId(Long userId);
    public Rating findByUserIdAndBookId(Long userId, Long bookId);
    public double getAverageRatingByBookId(Long bookId);
    public long countRatingsByBookId(Long bookId);
    public long countRatingsByUserId(Long userId);
    public long countAll();
}
