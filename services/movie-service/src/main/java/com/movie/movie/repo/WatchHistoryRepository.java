package com.movie.movie.repo;

import com.movie.movie.model.WatchHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 观看历史数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface WatchHistoryRepository extends JpaRepository<WatchHistoryEntity, Long> {

    /**
     * 查找用户的观看历史（去重，保留最近）。
     *
     * @param userId 用户ID
     * @return 观看历史列表（按时间倒序）
     */
    List<WatchHistoryEntity> findByUserIdOrderByWatchedAtDesc(Long userId);

    /**
     * 查找用户对某电影的观看记录。
     *
     * @param userId  用户ID
     * @param movieId 电影ID
     * @return 观看记录
     */
    Optional<WatchHistoryEntity> findByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * 删除用户的观看历史（用于去重时删除旧记录）。
     *
     * @param userId  用户ID
     * @param movieId 电影ID
     */
    void deleteByUserIdAndMovieId(Long userId, Long movieId);
}
