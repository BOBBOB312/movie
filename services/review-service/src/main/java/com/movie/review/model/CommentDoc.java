package com.movie.review.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

/**
 * 评论文档。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Document("comments")
@CompoundIndex(name = "review_created_idx", def = "{'reviewId': 1, 'createdAt': 1}")
public class CommentDoc {

    @Id
    private String id;

    private String commentId = UUID.randomUUID().toString();

    private String reviewId;

    private Long userId;

    private String username;

    private String content;

    private Instant createdAt = Instant.now();

    public String getCommentId() { return commentId; }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Instant getCreatedAt() { return createdAt; }
}
