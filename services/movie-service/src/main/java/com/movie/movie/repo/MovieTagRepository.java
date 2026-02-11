package com.movie.movie.repo;

import com.movie.movie.model.MovieTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 电影标签关联数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface MovieTagRepository extends JpaRepository<MovieTagEntity, Long> {

    List<MovieTagEntity> findByMovieId(Long movieId);

    List<MovieTagEntity> findByTagId(Long tagId);

    void deleteByMovieId(Long movieId);
}
