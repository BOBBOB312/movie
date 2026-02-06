package com.movie.movie.repo;

import com.movie.movie.model.MovieEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<MovieEntity, Long> {
    Page<MovieEntity> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
}
