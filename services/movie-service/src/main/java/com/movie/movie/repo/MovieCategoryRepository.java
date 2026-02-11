package com.movie.movie.repo;

import com.movie.movie.model.MovieCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 电影分类关联数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface MovieCategoryRepository extends JpaRepository<MovieCategoryEntity, Long> {

    List<MovieCategoryEntity> findByMovieId(Long movieId);

    List<MovieCategoryEntity> findByCategoryId(Long categoryId);

    void deleteByMovieId(Long movieId);
}
