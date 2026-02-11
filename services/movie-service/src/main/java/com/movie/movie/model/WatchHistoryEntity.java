package com.movie.movie.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 观看历史实体。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Entity
@Table(name = "watch_history")
public class WatchHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long movieId;
    private LocalDateTime watchedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public LocalDateTime getWatchedAt() { return watchedAt; }
    public void setWatchedAt(LocalDateTime watchedAt) { this.watchedAt = watchedAt; }
}
