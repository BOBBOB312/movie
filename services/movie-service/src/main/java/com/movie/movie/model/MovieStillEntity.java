package com.movie.movie.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 电影剧照实体。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Entity
@Table(name = "movie_stills")
public class MovieStillEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long movieId;

    /**
     * 剧照URL
     */
    private String imageUrl;

    /**
     * 图片描述
     */
    private String description;

    /**
     * 排序序号
     */
    private Integer sortOrder = 0;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
