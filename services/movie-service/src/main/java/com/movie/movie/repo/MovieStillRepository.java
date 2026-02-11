package com.movie.movie.repo;

import com.movie.movie.model.MovieStillEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 电影剧照数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface MovieStillRepository extends JpaRepository<MovieStillEntity, Long> {

    List<MovieStillEntity> findByMovieIdOrderBySortOrderAsc(Long movieId);

    void deleteByMovieId(Long movieId);
}
