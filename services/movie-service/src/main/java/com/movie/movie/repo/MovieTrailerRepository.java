package com.movie.movie.repo;

import com.movie.movie.model.MovieTrailerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 电影预告片数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface MovieTrailerRepository extends JpaRepository<MovieTrailerEntity, Long> {

    List<MovieTrailerEntity> findByMovieIdOrderBySortOrderAsc(Long movieId);

    void deleteByMovieId(Long movieId);
}
