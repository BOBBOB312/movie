package com.movie.recommend.controller;

import com.movie.recommend.dto.CommonResponse;
import com.movie.recommend.model.MovieEntity;
import com.movie.recommend.service.RecommendService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 推荐控制器。
 * <p>
 * 处理电影推荐相关的HTTP请求，包括获取推荐列表和接收用户行为事件。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    /**
     * 获取用户推荐列表。
     * <p>
     * 根据用户ID返回推荐的电影列表。使用协同过滤、内容推荐和热门推荐的组合算法。
     *
     * @param userId 用户ID
     * @param limit  返回数量限制（默认20）
     * @return 推荐电影列表
     */
    @GetMapping
    public CommonResponse<List<Map<String, Object>>> recommend(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "20") int limit) {

        List<MovieEntity> movies = recommendService.recommendForUser(userId, limit);

        // 转换为响应格式
        List<Map<String, Object>> result = movies.stream()
            .map(this::convertToMap)
            .collect(Collectors.toList());

        return CommonResponse.ok(result);
    }

    /**
     * 获取热门电影列表。
     *
     * @param limit 返回数量限制（默认10）
     * @return 热门电影列表
     */
    @GetMapping("/popular")
    public CommonResponse<List<Map<String, Object>>> popular(
            @RequestParam(defaultValue = "10") int limit) {

        List<MovieEntity> movies = recommendService.getPopularMovies(limit);

        List<Map<String, Object>> result = movies.stream()
            .map(this::convertToMap)
            .collect(Collectors.toList());

        return CommonResponse.ok(result);
    }

    /**
     * 接收用户行为事件。
     * <p>
     * 用于收集用户行为数据（如浏览、评分等），用于改进推荐算法。
     *
     * @param body 事件数据，包含 userId、movieId、action、score（可选）
     * @return 处理成功响应
     */
    @PostMapping("/events")
    public CommonResponse<String> ingest(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        Long movieId = Long.valueOf(body.get("movieId").toString());
        String action = (String) body.get("action");
        Integer score = body.get("score") != null ?
            Integer.valueOf(body.get("score").toString()) : null;

        recommendService.recordUserAction(userId, movieId, action, score);
        return CommonResponse.ok("synced");
    }

    /**
     * 将电影实体转换为Map格式。
     *
     * @param movie 电影实体
     * @return Map格式
     */
    private Map<String, Object> convertToMap(MovieEntity movie) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", movie.getId());
        map.put("title", movie.getTitle());
        map.put("releaseYear", movie.getReleaseYear());
        map.put("genre", movie.getGenre());
        map.put("director", movie.getDirector());
        map.put("posterUrl", movie.getPosterUrl());
        return map;
    }
}
