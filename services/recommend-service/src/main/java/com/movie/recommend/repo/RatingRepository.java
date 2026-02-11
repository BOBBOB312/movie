package com.movie.recommend.repo;

import com.movie.recommend.model.RatingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评分数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface RatingRepository extends JpaRepository<RatingEntity, Long> {

    /**
     * 查找用户的所有评分。
     *
     * @param userId 用户ID
     * @return 评分列表
     */
    List<RatingEntity> findByUserId(Long userId);

    /**
     * 查找电影的所有评分。
     *
     * @param movieId 电影ID
     * @return 评分列表
     */
    List<RatingEntity> findByMovieId(Long movieId);

    /**
     * 获取所有评分记录（用于协同过滤）。
     *
     * @return 所有评分
     */
    List<RatingEntity> findAll();

    /**
     * 获取用户评分的电影ID列表。
     *
     * @param userId 用户ID
     * @return 电影ID列表
     */
    @Query("SELECT r.movieId FROM RatingEntity r WHERE r.userId = ?1")
    List<Long> findMovieIdsByUserId(Long userId);

    /**
     * 获取电影的平均评分。
     *
     * @param movieId 电影ID
     * @return 平均评分
     */
    @Query("SELECT AVG(r.score) FROM RatingEntity r WHERE r.movieId = ?1")
    Double findAverageScoreByMovieId(Long movieId);

    /**
     * 获取评分数最多的电影（热门）。
     *
     * @param limit 限制数量
     * @return 电影ID列表
     */
    @Query("SELECT r.movieId FROM RatingEntity r GROUP BY r.movieId ORDER BY COUNT(r) DESC LIMIT ?1")
    List<Long> findMostRatedMovies(int limit);
}
