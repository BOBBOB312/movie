package com.movie.movie.controller;

import com.movie.movie.dto.CommonResponse;
import com.movie.movie.exception.BusinessException;
import com.movie.movie.exception.ForbiddenException;
import com.movie.movie.exception.NotFoundException;
import com.movie.movie.model.MovieEntity;
import com.movie.movie.model.RatingEntity;
import com.movie.movie.repo.MovieRepository;
import com.movie.movie.repo.RatingRepository;
import com.movie.movie.security.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 电影控制器。
 * <p>
 * 处理电影相关的HTTP请求，包括查询电影列表、查看详情、创建电影、评分等功能。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final JwtParser jwtParser;

    /**
     * 构造电影控制器。
     *
     * @param movieRepository 电影数据仓库
     * @param ratingRepository 评分数据仓库
     * @param jwtParser JWT解析器
     */
    public MovieController(MovieRepository movieRepository, RatingRepository ratingRepository, JwtParser jwtParser) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
        this.jwtParser = jwtParser;
    }

    /**
     * 查询电影列表。
     *
     * @param keyword 搜索关键词（按标题模糊查询）
     * @param page    页码，从0开始
     * @param size    每页大小
     * @return 分页结果，包含电影列表和总数
     */
    @GetMapping
    public CommonResponse<Map<String, Object>> list(@RequestParam(defaultValue = "") String keyword,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        var result = movieRepository.findByTitleContainingIgnoreCase(keyword, PageRequest.of(page, size));
        return CommonResponse.ok(Map.of(
                "content", result.getContent(),
                "total", result.getTotalElements(),
                "page", page,
                "size", size
        ));
    }

    /**
     * 查看电影详情。
     *
     * @param id 电影ID
     * @return 电影详情
     * @throws NotFoundException 当电影不存在时抛出
     */
    @GetMapping("/{id}")
    public CommonResponse<MovieEntity> detail(@PathVariable Long id) {
        return CommonResponse.ok(movieRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("movie not found")));
    }

    /**
     * 创建电影（管理员权限）。
     *
     * @param auth  Authorization请求头
     * @param movie 电影信息
     * @return 创建成功的电影
     * @throws ForbiddenException 当用户不是管理员时抛出
     */
    @PostMapping
    public CommonResponse<MovieEntity> create(@RequestHeader("Authorization") String auth,
                                               @RequestBody MovieEntity movie) {
        Claims claims = jwtParser.parseBearer(auth);
        String role = claims.get("role", String.class);
        if (!"ROLE_ADMIN".equals(role) && !"ADMIN".equals(role)) {
            throw new ForbiddenException("admin role required");
        }
        return CommonResponse.ok(movieRepository.save(movie));
    }

    /**
     * 为电影评分。
     *
     * @param id    电影ID
     * @param auth  Authorization请求头
     * @param body  请求体，包含评分（1-10）
     * @return 评分成功响应
     * @throws BusinessException 当评分不在1-10范围内时抛出
     */
    @PostMapping("/{id}/ratings")
    public CommonResponse<String> rate(@PathVariable Long id,
                                        @RequestHeader("Authorization") String auth,
                                        @RequestBody Map<String, Integer> body) {
        int score = body.getOrDefault("score", 0);
        if (score < 1 || score > 10) {
            throw new BusinessException(400, "score must be between 1 and 10");
        }
        Claims claims = jwtParser.parseBearer(auth);
        Long userId = Long.valueOf(claims.getSubject());

        RatingEntity rating = ratingRepository.findByUserIdAndMovieId(userId, id).orElseGet(RatingEntity::new);
        rating.setUserId(userId);
        rating.setMovieId(id);
        rating.setScore(score);
        ratingRepository.save(rating);
        return CommonResponse.ok("rated");
    }

    /**
     * 获取电影评分统计。
     *
     * @param id 电影ID
     * @return 评分统计信息，包含平均分、总评分数、各分数分布
     */
    @GetMapping("/{id}/ratings/summary")
    public CommonResponse<Map<String, Object>> summary(@PathVariable Long id) {
        List<RatingEntity> list = ratingRepository.findByMovieId(id);
        double avg = list.stream().mapToInt(RatingEntity::getScore).average().orElse(0);
        Map<Integer, Long> distribution = new HashMap<>();
        for (int i = 1; i <= 10; i++) {
            int score = i;
            distribution.put(score, list.stream().filter(r -> r.getScore() == score).count());
        }
        return CommonResponse.ok(Map.of(
                "movieId", id,
                "avgScore", avg,
                "total", list.size(),
                "distribution", distribution
        ));
    }
}
