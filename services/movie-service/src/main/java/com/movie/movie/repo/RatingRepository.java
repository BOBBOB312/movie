package com.movie.movie.repo;

import com.movie.movie.model.RatingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<RatingEntity, Long> {
    Optional<RatingEntity> findByUserIdAndMovieId(Long userId, Long movieId);
    List<RatingEntity> findByMovieId(Long movieId);
}
