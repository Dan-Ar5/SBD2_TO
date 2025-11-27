package com.library.books.service;

import java.util.List;

import com.library.books.dto.rating.CreateUpdateRatingRequest;
import com.library.books.dto.rating.RatingResponse;
import com.library.books.model.Rating;
import com.library.books.repository.ratings.RatingRepository;

public class RatingService {
    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public void createRating(CreateUpdateRatingRequest request) {
        Rating rating = new Rating();
        mapRequestToEntity(request, rating);
        ratingRepository.save(rating);
    }
    
    public List<RatingResponse> findAll() {
        List<Rating> ratings = ratingRepository.findAll();
        return ratings.stream().map(this::mapEntityToResponse).toList();
    }

    public RatingResponse findById(long ratingId) {
        Rating rating = ratingRepository.findById(ratingId);
        if (rating != null) {
            return mapEntityToResponse(rating);
        }
        return null;
    }
    
    public void updateRating(long ratingId, CreateUpdateRatingRequest request) {
        Rating rating = ratingRepository.findById(ratingId);
        if (rating != null) {
            mapRequestToEntity(request, rating);
            ratingRepository.update(rating);
        }
    }

    public void deleteRating(long ratingId) {
        ratingRepository.delete(ratingId);
    }
    
    // ================ MÉTODOS PRIVADOS ================
    
    /**
     * Mapea los datos del request a la entidad Rating
     */
    private void mapRequestToEntity(CreateUpdateRatingRequest request, Rating rating) {
        rating.setUserId(request.userId);
        rating.setBookId(request.bookId);
        rating.setRating(request.rating);
        rating.setReview(request.review);
    }
    
    /**
     * Mapea la entidad Rating a RatingResponse
     */
    private RatingResponse mapEntityToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.ratingId = rating.getRatingId();
        response.userId = rating.getUserId();
        response.bookId = rating.getBookId();
        response.rating = rating.getRating();
        response.review = rating.getReview();
        return response;
    }
}
