package com.movie.movie.repo;

import com.movie.movie.model.FavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 收藏数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteEntity, Long> {

    /**
     * 查找用户的收藏列表。
     *
     * @param userId 用户ID
     * @return 收藏列表（按时间倒序）
     */
    List<FavoriteEntity> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 查找用户是否收藏了某电影。
     *
     * @param userId  用户ID
     * @param movieId 电影ID
     * @return 收藏记录
     */
    Optional<FavoriteEntity> findByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * 删除用户的某条收藏。
     *
     * @param userId  用户ID
     * @param movieId 电影ID
     */
    void deleteByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * 统计用户收藏数量。
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    long countByUserId(Long userId);
}
