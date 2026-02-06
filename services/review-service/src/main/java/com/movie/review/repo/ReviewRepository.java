package com.movie.review.repo;

import com.movie.review.model.ReviewDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<ReviewDoc, String> {
    List<ReviewDoc> findByMovieIdOrderByCreatedAtDesc(Long movieId);
    List<ReviewDoc> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<ReviewDoc> findByReviewId(String reviewId);
}
