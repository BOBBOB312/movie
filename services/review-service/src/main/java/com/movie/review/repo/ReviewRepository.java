package com.movie.review.repo;

import com.movie.review.model.ReviewDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<ReviewDoc, String> {
    List<ReviewDoc> findByMovieIdOrderByCreatedAtDesc(Long movieId);
    List<ReviewDoc> findByMovieIdAndStatusOrderByCreatedAtDesc(Long movieId, String status);
    List<ReviewDoc> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ReviewDoc> findByStatusOrderByCreatedAtDesc(String status);
    Optional<ReviewDoc> findByReviewId(String reviewId);
    Optional<ReviewDoc> findByReviewIdAndStatus(String reviewId, String status);
}
