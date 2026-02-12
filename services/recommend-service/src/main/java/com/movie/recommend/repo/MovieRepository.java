package com.movie.recommend.repo;

import com.movie.recommend.model.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 电影数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

    /**
     * 按类型查找电影。
     *
     * @param genre 电影类型
     * @return 电影列表
     */
    List<MovieEntity> findByGenreContainingIgnoreCase(String genre);

    /**
     * 获取高分电影（按平均分排序）。
     *
     * @param limit 限制数量
     * @return 电影列表
     */
    @Query(value = "SELECT m.* FROM movies m JOIN ratings r ON m.id = r.movie_id " +
                   "GROUP BY m.id ORDER BY AVG(r.score) DESC LIMIT ?1", nativeQuery = true)
    List<MovieEntity> findTopRatedMovies(int limit);

    /**
     * 获取最新电影。
     *
     * @param limit 限制数量
     * @return 电影列表
     */
    @Query(value = "SELECT * FROM movies ORDER BY release_year DESC LIMIT ?1", nativeQuery = true)
    List<MovieEntity> findLatestMovies(int limit);
}
