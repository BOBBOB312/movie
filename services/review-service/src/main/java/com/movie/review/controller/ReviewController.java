package com.movie.review.controller;

import com.movie.review.dto.CommonResponse;
import com.movie.review.model.ReviewDoc;
import com.movie.review.repo.ReviewRepository;
import com.movie.review.security.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ReviewController {
    private final ReviewRepository reviewRepository;
    private final JwtParser jwtParser;

    public ReviewController(ReviewRepository reviewRepository, JwtParser jwtParser) {
        this.reviewRepository = reviewRepository;
        this.jwtParser = jwtParser;
    }

    @PostMapping("/api/v1/movies/{movieId}/reviews")
    public CommonResponse<ReviewDoc> create(@PathVariable Long movieId,
                                            @RequestHeader("Authorization") String auth,
                                            @RequestBody Map<String, Object> body) {
        Claims claims = jwtParser.parseBearer(auth);
        ReviewDoc doc = new ReviewDoc();
        doc.setMovieId(movieId);
        doc.setUserId(Long.valueOf(claims.getSubject()));
        doc.setUsername(claims.get("username", String.class));
        doc.setTitle((String) body.getOrDefault("title", ""));
        doc.setContent((String) body.getOrDefault("content", ""));
        Object spoiler = body.get("spoiler");
        doc.setSpoiler(spoiler instanceof Boolean ? (Boolean) spoiler : false);
        return CommonResponse.ok(reviewRepository.save(doc));
    }

    @GetMapping("/api/v1/movies/{movieId}/reviews")
    public CommonResponse<List<ReviewDoc>> listByMovie(@PathVariable Long movieId) {
        return CommonResponse.ok(reviewRepository.findByMovieIdOrderByCreatedAtDesc(movieId));
    }

    @GetMapping("/api/v1/reviews/{reviewId}")
    public CommonResponse<ReviewDoc> detail(@PathVariable String reviewId) {
        return CommonResponse.ok(reviewRepository.findByReviewId(reviewId).orElseThrow(() -> new RuntimeException("review not found")));
    }

    @PostMapping("/api/v1/reviews/{reviewId}/like")
    public CommonResponse<String> like(@PathVariable String reviewId,
                                       @RequestHeader("Authorization") String auth) {
        jwtParser.parseBearer(auth);
        ReviewDoc review = reviewRepository.findByReviewId(reviewId).orElseThrow(() -> new RuntimeException("review not found"));
        review.setLikeCount(review.getLikeCount() + 1);
        reviewRepository.save(review);
        return CommonResponse.ok("liked");
    }

    @GetMapping("/api/v1/reviews/me")
    public CommonResponse<List<ReviewDoc>> myReviews(@RequestHeader("Authorization") String auth) {
        Claims claims = jwtParser.parseBearer(auth);
        Long userId = Long.valueOf(claims.getSubject());
        return CommonResponse.ok(reviewRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }
}
