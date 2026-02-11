package com.movie.movie.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 电影预告片实体。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Entity
@Table(name = "movie_trailers")
public class MovieTrailerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long movieId;

    /**
     * 预告片标题
     */
    private String title;

    /**
     * 视频URL或嵌入代码
     */
    private String videoUrl;

    /**
     * 封面图URL
     */
    private String coverUrl;

    /**
     * 时长（秒）
     */
    private Integer duration;

    /**
     * 排序序号
     */
    private Integer sortOrder = 0;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
