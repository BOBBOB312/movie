package com.movie.review.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document("reviews")
@CompoundIndexes({
        @CompoundIndex(name = "movie_created_idx", def = "{'movieId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "user_created_idx", def = "{'userId': 1, 'createdAt': -1}")
})
public class ReviewDoc {
    @Id
    private String id;
    private String reviewId = UUID.randomUUID().toString();
    private Long movieId;
    private Long userId;
    private String username;
    private String title;
    private String content;
    private List<String> tags = new ArrayList<>();
    private Boolean spoiler = false;
    private Long likeCount = 0L;
    private String status = "PENDING";
    private String rejectReason;
    private Instant createdAt = Instant.now();

    public String getReviewId() { return reviewId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public Boolean getSpoiler() { return spoiler; }
    public void setSpoiler(Boolean spoiler) { this.spoiler = spoiler; }
    public Long getLikeCount() { return likeCount; }
    public void setLikeCount(Long likeCount) { this.likeCount = likeCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public Instant getCreatedAt() { return createdAt; }
}
