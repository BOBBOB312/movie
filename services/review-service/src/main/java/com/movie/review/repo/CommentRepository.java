package com.movie.review.repo;

import com.movie.review.model.CommentDoc;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评论数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface CommentRepository extends MongoRepository<CommentDoc, String> {

    /**
     * 查找影评的所有评论。
     *
     * @param reviewId 影评ID
     * @return 评论列表（按时间正序）
     */
    List<CommentDoc> findByReviewIdOrderByCreatedAtAsc(String reviewId);

    /**
     * 统计影评的评论数量。
     *
     * @param reviewId 影评ID
     * @return 评论数量
     */
    long countByReviewId(String reviewId);
}
