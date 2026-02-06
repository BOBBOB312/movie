package com.movie.movie.controller;

import com.movie.movie.dto.CommonResponse;
import com.movie.movie.model.MovieEntity;
import com.movie.movie.model.RatingEntity;
import com.movie.movie.repo.MovieRepository;
import com.movie.movie.repo.RatingRepository;
import com.movie.movie.security.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final JwtParser jwtParser;

    public MovieController(MovieRepository movieRepository, RatingRepository ratingRepository, JwtParser jwtParser) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
        this.jwtParser = jwtParser;
    }

    @GetMapping
    public CommonResponse<Map<String, Object>> list(@RequestParam(defaultValue = "") String keyword,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        var result = movieRepository.findByTitleContainingIgnoreCase(keyword, PageRequest.of(page, size));
        return CommonResponse.ok(Map.of(
                "content", result.getContent(),
                "total", result.getTotalElements(),
                "page", page,
                "size", size
        ));
    }

    @GetMapping("/{id}")
    public CommonResponse<MovieEntity> detail(@PathVariable Long id) {
        return CommonResponse.ok(movieRepository.findById(id).orElseThrow(() -> new RuntimeException("movie not found")));
    }

    @PostMapping
    public CommonResponse<MovieEntity> create(@RequestHeader("Authorization") String auth,
                                              @RequestBody MovieEntity movie) {
        Claims claims = jwtParser.parseBearer(auth);
        String role = claims.get("role", String.class);
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("admin role required");
        }
        return CommonResponse.ok(movieRepository.save(movie));
    }

    @PostMapping("/{id}/ratings")
    public CommonResponse<String> rate(@PathVariable Long id,
                                       @RequestHeader("Authorization") String auth,
                                       @RequestBody Map<String, Integer> body) {
        int score = body.getOrDefault("score", 0);
        if (score < 1 || score > 10) {
            throw new RuntimeException("score must be between 1 and 10");
        }
        Claims claims = jwtParser.parseBearer(auth);
        Long userId = Long.valueOf(claims.getSubject());

        RatingEntity rating = ratingRepository.findByUserIdAndMovieId(userId, id).orElseGet(RatingEntity::new);
        rating.setUserId(userId);
        rating.setMovieId(id);
        rating.setScore(score);
        ratingRepository.save(rating);
        return CommonResponse.ok("rated");
    }

    @GetMapping("/{id}/ratings/summary")
    public CommonResponse<Map<String, Object>> summary(@PathVariable Long id) {
        List<RatingEntity> list = ratingRepository.findByMovieId(id);
        double avg = list.stream().mapToInt(RatingEntity::getScore).average().orElse(0);
        Map<Integer, Long> distribution = new HashMap<>();
        for (int i = 1; i <= 10; i++) {
            int score = i;
            distribution.put(score, list.stream().filter(r -> r.getScore() == score).count());
        }
        return CommonResponse.ok(Map.of(
                "movieId", id,
                "avgScore", avg,
                "total", list.size(),
                "distribution", distribution
        ));
    }
}
