package com.movie.review.controller;

import com.movie.review.dto.CommonResponse;
import com.movie.review.exception.BusinessException;
import com.movie.review.exception.ForbiddenException;
import com.movie.review.exception.NotFoundException;
import com.movie.review.model.CommentDoc;
import com.movie.review.model.ReviewDoc;
import com.movie.review.repo.CommentRepository;
import com.movie.review.repo.ReviewRepository;
import com.movie.review.security.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 影评控制器。
 * <p>
 * 处理影评相关的HTTP请求，包括创建影评、查看影评、点赞、评论、审核等功能。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final CommentRepository commentRepository;
    private final JwtParser jwtParser;

    /**
     * 构造影评控制器。
     *
     * @param reviewRepository  影评数据仓库
     * @param commentRepository 评论数据仓库
     * @param jwtParser         JWT解析器
     */
    public ReviewController(ReviewRepository reviewRepository, CommentRepository commentRepository, JwtParser jwtParser) {
        this.reviewRepository = reviewRepository;
        this.commentRepository = commentRepository;
        this.jwtParser = jwtParser;
    }

    /**
     * 创建影评。
     *
     * @param movieId 电影ID
     * @param auth    Authorization请求头
     * @param body    请求体，包含标题、内容、标签、是否剧透
     * @return 创建的影评
     */
    @PostMapping("/api/v1/movies/{movieId}/reviews")
    public CommonResponse<ReviewDoc> create(@PathVariable Long movieId,
                                             @RequestHeader("Authorization") String auth,
                                             @RequestBody Map<String, Object> body) {
        Claims claims = jwtParser.parseBearer(auth);
        ReviewDoc doc = new ReviewDoc();
        doc.setMovieId(movieId);
        doc.setUserId(Long.valueOf(claims.getSubject()));
        doc.setUsername(claims.get("username", String.class));
        doc.setTitle((String) body.getOrDefault("title", ""));
        doc.setContent((String) body.getOrDefault("content", ""));
        Object tags = body.get("tags");
        if (tags instanceof List<?>) {
            doc.setTags(((List<?>) tags).stream().map(String::valueOf).toList());
        }
        Object spoiler = body.get("spoiler");
        doc.setSpoiler(spoiler instanceof Boolean ? (Boolean) spoiler : false);
        doc.setStatus("PENDING");
        return CommonResponse.ok(reviewRepository.save(doc));
    }

    /**
     * 查询电影的已审核影评列表。
     *
     * @param movieId 电影ID
     * @return 影评列表，按创建时间倒序排列
     */
    @GetMapping("/api/v1/movies/{movieId}/reviews")
    public CommonResponse<List<ReviewDoc>> listByMovie(@PathVariable Long movieId) {
        return CommonResponse.ok(reviewRepository.findByMovieIdAndStatusOrderByCreatedAtDesc(movieId, "APPROVED"));
    }

    /**
     * 查看影评详情。
     * <p>
     * 已审核的影评所有人可见，待审核或已拒绝的影评只有作者和管理员可见。
     *
     * @param reviewId 影评ID
     * @param auth     Authorization请求头（可选）
     * @return 影评详情
     * @throws NotFoundException 当影评不存在或无权查看时抛出
     */
    @GetMapping("/api/v1/reviews/{reviewId}")
    public CommonResponse<ReviewDoc> detail(@PathVariable String reviewId,
                                             @RequestHeader(value = "Authorization", required = false) String auth) {
        Optional<ReviewDoc> approved = reviewRepository.findByReviewIdAndStatus(reviewId, "APPROVED");
        if (approved.isPresent()) {
            return CommonResponse.ok(approved.get());
        }

        if (auth == null || auth.isBlank()) {
            throw new NotFoundException("review not found");
        }

        Claims claims = jwtParser.parseBearer(auth);
        ReviewDoc review = reviewRepository.findByReviewId(reviewId)
                .orElseThrow(() -> new NotFoundException("review not found"));
        if (!isAdmin(claims) && !Long.valueOf(claims.getSubject()).equals(review.getUserId())) {
            throw new NotFoundException("review not found");
        }
        return CommonResponse.ok(review);
    }

    /**
     * 点赞影评。
     *
     * @param reviewId 影评ID
     * @param auth     Authorization请求头
     * @return 点赞成功响应
     * @throws NotFoundException 当影评不存在时抛出
     */
    @PostMapping("/api/v1/reviews/{reviewId}/like")
    public CommonResponse<String> like(@PathVariable String reviewId,
                                        @RequestHeader("Authorization") String auth) {
        jwtParser.parseBearer(auth);
        ReviewDoc review = reviewRepository.findByReviewIdAndStatus(reviewId, "APPROVED")
                .orElseThrow(() -> new NotFoundException("review not found"));
        review.setLikeCount(review.getLikeCount() + 1);
        reviewRepository.save(review);
        return CommonResponse.ok("liked");
    }

    /**
     * 获取当前用户的影评列表。
     *
     * @param auth Authorization请求头
     * @return 当前用户的影评列表
     */
    @GetMapping("/api/v1/reviews/me")
    public CommonResponse<List<ReviewDoc>> myReviews(@RequestHeader("Authorization") String auth) {
        Claims claims = jwtParser.parseBearer(auth);
        Long userId = Long.valueOf(claims.getSubject());
        return CommonResponse.ok(reviewRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    /**
     * 创建评论。
     *
     * @param reviewId 影评ID
     * @param auth     Authorization请求头
     * @param body     请求体，包含评论内容
     * @return 创建的评论
     * @throws BusinessException 当评论内容为空时抛出
     * @throws NotFoundException 当影评不存在时抛出
     */
    @PostMapping("/api/v1/reviews/{reviewId}/comments")
    public CommonResponse<CommentDoc> createComment(@PathVariable String reviewId,
                                                      @RequestHeader("Authorization") String auth,
                                                      @RequestBody Map<String, Object> body) {
        Claims claims = jwtParser.parseBearer(auth);
        ReviewDoc review = reviewRepository.findByReviewIdAndStatus(reviewId, "APPROVED")
                .orElseThrow(() -> new NotFoundException("review not found"));

        String content = String.valueOf(body.getOrDefault("content", "")).trim();
        if (content.isBlank()) {
            throw new BusinessException("comment content is required");
        }

        CommentDoc comment = new CommentDoc();
        comment.setReviewId(review.getReviewId());
        comment.setUserId(Long.valueOf(claims.getSubject()));
        comment.setUsername(claims.get("username", String.class));
        comment.setContent(content);
        return CommonResponse.ok(commentRepository.save(comment));
    }

    /**
     * 查询影评的评论列表。
     *
     * @param reviewId 影评ID
     * @return 评论列表，按创建时间正序排列
     * @throws NotFoundException 当影评不存在时抛出
     */
    @GetMapping("/api/v1/reviews/{reviewId}/comments")
    public CommonResponse<List<CommentDoc>> listComments(@PathVariable String reviewId) {
        reviewRepository.findByReviewIdAndStatus(reviewId, "APPROVED")
                .orElseThrow(() -> new NotFoundException("review not found"));
        return CommonResponse.ok(commentRepository.findByReviewIdOrderByCreatedAtAsc(reviewId));
    }

    /**
     * 获取待审核影评列表（管理员）。
     *
     * @param auth Authorization请求头
     * @return 待审核影评列表
     * @throws ForbiddenException 当用户不是管理员时抛出
     */
    @GetMapping("/api/v1/admin/reviews/pending")
    public CommonResponse<List<ReviewDoc>> pendingReviews(@RequestHeader("Authorization") String auth) {
        Claims claims = jwtParser.parseBearer(auth);
        requireAdmin(claims);
        return CommonResponse.ok(reviewRepository.findByStatusOrderByCreatedAtDesc("PENDING"));
    }

    /**
     * 审核通过影评（管理员）。
     *
     * @param reviewId 影评ID
     * @param auth     Authorization请求头
     * @return 审核成功响应
     * @throws ForbiddenException 当用户不是管理员时抛出
     * @throws NotFoundException  当影评不存在时抛出
     */
    @PostMapping("/api/v1/admin/reviews/{reviewId}/approve")
    public CommonResponse<String> approveReview(@PathVariable String reviewId,
                                                 @RequestHeader("Authorization") String auth) {
        Claims claims = jwtParser.parseBearer(auth);
        requireAdmin(claims);

        ReviewDoc review = reviewRepository.findByReviewId(reviewId)
                .orElseThrow(() -> new NotFoundException("review not found"));
        review.setStatus("APPROVED");
        review.setRejectReason(null);
        reviewRepository.save(review);
        return CommonResponse.ok("approved");
    }

    /**
     * 拒绝影评（管理员）。
     *
     * @param reviewId 影评ID
     * @param auth     Authorization请求头
     * @param body     请求体，包含拒绝原因（可选）
     * @return 拒绝成功响应
     * @throws ForbiddenException 当用户不是管理员时抛出
     * @throws NotFoundException  当影评不存在时抛出
     */
    @PostMapping("/api/v1/admin/reviews/{reviewId}/reject")
    public CommonResponse<String> rejectReview(@PathVariable String reviewId,
                                                @RequestHeader("Authorization") String auth,
                                                @RequestBody(required = false) Map<String, Object> body) {
        Claims claims = jwtParser.parseBearer(auth);
        requireAdmin(claims);

        ReviewDoc review = reviewRepository.findByReviewId(reviewId)
                .orElseThrow(() -> new NotFoundException("review not found"));
        review.setStatus("REJECTED");
        String reason = body == null ? null : String.valueOf(body.getOrDefault("reason", ""));
        review.setRejectReason(reason == null || reason.isBlank() ? null : reason.trim());
        reviewRepository.save(review);
        return CommonResponse.ok("rejected");
    }

    /**
     * 检查是否为管理员。
     *
     * @param claims JWT Claims
     * @throws ForbiddenException 当用户不是管理员时抛出
     */
    private void requireAdmin(Claims claims) {
        if (!isAdmin(claims)) {
            throw new ForbiddenException("admin role required");
        }
    }

    /**
     * 判断是否为管理员。
     *
     * @param claims JWT Claims
     * @return 是否为管理员
     */
    private boolean isAdmin(Claims claims) {
        String role = claims.get("role", String.class);
        return "ROLE_ADMIN".equals(role) || "ADMIN".equals(role);
    }
}
