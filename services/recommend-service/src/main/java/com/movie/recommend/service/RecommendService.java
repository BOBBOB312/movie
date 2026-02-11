package com.movie.recommend.service;

import com.movie.recommend.model.MovieEntity;
import com.movie.recommend.model.RatingEntity;
import com.movie.recommend.repo.MovieRepository;
import com.movie.recommend.repo.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务。
 * <p>
 * 提供多种推荐算法：
 * 1. 协同过滤推荐 - 基于用户相似度
 * 2. 内容推荐 - 基于电影类型
 * 3. 热门推荐 - 基于评分数量和平均分
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class RecommendService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RecommendService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    /**
     * 获取用户推荐列表（综合推荐）。
     * <p>
     * 结合协同过滤、内容推荐和热门推荐。
     *
     * @param userId 用户ID
     * @param limit  返回数量限制
     * @return 推荐电影列表
     */
    public List<MovieEntity> recommendForUser(Long userId, int limit) {
        // 获取用户已评分的电影
        List<Long> ratedMovieIds = ratingRepository.findMovieIdsByUserId(userId);

        if (ratedMovieIds.isEmpty()) {
            // 新用户：返回热门推荐
            return getPopularMovies(limit);
        }

        // 综合推荐结果
        Set<Long> recommendedMovieIds = new LinkedHashSet<>();

        // 1. 协同过滤推荐（权重最高）
        List<Long> collaborativeIds = collaborativeFiltering(userId, limit / 2);
        recommendedMovieIds.addAll(collaborativeIds);

        // 2. 内容推荐
        List<Long> contentIds = contentBasedRecommendation(userId, limit / 3);
        recommendedMovieIds.addAll(contentIds);

        // 3. 热门推荐（填充剩余）
        if (recommendedMovieIds.size() < limit) {
            List<Long> popularIds = getPopularMovieIds(limit - recommendedMovieIds.size());
            recommendedMovieIds.addAll(popularIds);
        }

        // 过滤掉已评分的电影
        recommendedMovieIds.removeAll(ratedMovieIds);

        // 获取电影详情
        List<MovieEntity> result = new ArrayList<>();
        for (Long movieId : recommendedMovieIds) {
            movieRepository.findById(movieId).ifPresent(result::add);
            if (result.size() >= limit) break;
        }

        return result;
    }

    /**
     * 协同过滤推荐（基于用户相似度）。
     * <p>
     * 找到与目标用户评分相似的其他用户，推荐他们喜欢的电影。
     *
     * @param userId 目标用户ID
     * @param limit  返回数量限制
     * @return 推荐电影ID列表
     */
    public List<Long> collaborativeFiltering(Long userId, int limit) {
        // 获取所有评分数据
        List<RatingEntity> allRatings = ratingRepository.findAll();

        // 构建用户-电影评分矩阵
        Map<Long, Map<Long, Integer>> userMovieMatrix = new HashMap<>();
        for (RatingEntity rating : allRatings) {
            userMovieMatrix
                .computeIfAbsent(rating.getUserId(), k -> new HashMap<>())
                .put(rating.getMovieId(), rating.getScore());
        }

        // 目标用户的评分
        Map<Long, Integer> targetUserRatings = userMovieMatrix.get(userId);
        if (targetUserRatings == null || targetUserRatings.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算与其他用户的相似度（皮尔逊相关系数简化版）
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Integer>> entry : userMovieMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(userId)) continue;

            Map<Long, Integer> otherUserRatings = entry.getValue();
            double similarity = calculateSimilarity(targetUserRatings, otherUserRatings);
            if (similarity > 0) {
                userSimilarities.put(otherUserId, similarity);
            }
        }

        // 按相似度排序
        List<Long> similarUsers = userSimilarities.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(10) // 取前10个相似用户
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        // 推荐相似用户喜欢但目标用户未评分的电影
        Map<Long, Double> movieScores = new HashMap<>();
        for (Long similarUserId : similarUsers) {
            double similarity = userSimilarities.get(similarUserId);
            Map<Long, Integer> similarUserRatings = userMovieMatrix.get(similarUserId);

            for (Map.Entry<Long, Integer> rating : similarUserRatings.entrySet()) {
                Long movieId = rating.getKey();
                if (!targetUserRatings.containsKey(movieId)) {
                    // 加权评分
                    movieScores.merge(movieId, rating.getValue() * similarity, Double::sum);
                }
            }
        }

        // 按加权评分排序返回
        return movieScores.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    /**
     * 内容推荐（基于电影类型）。
     * <p>
     * 根据用户喜欢的电影类型推荐相似电影。
     *
     * @param userId 用户ID
     * @param limit  返回数量限制
     * @return 推荐电影ID列表
     */
    public List<Long> contentBasedRecommendation(Long userId, int limit) {
        // 获取用户评分高的电影（>= 7分）
        List<RatingEntity> userRatings = ratingRepository.findByUserId(userId);
        List<Long> highRatedMovies = userRatings.stream()
            .filter(r -> r.getScore() >= 7)
            .map(RatingEntity::getMovieId)
            .collect(Collectors.toList());

        if (highRatedMovies.isEmpty()) {
            return Collections.emptyList();
        }

        // 统计用户喜欢的类型
        Map<String, Integer> genreCount = new HashMap<>();
        for (Long movieId : highRatedMovies) {
            movieRepository.findById(movieId).ifPresent(movie -> {
                String genre = movie.getGenre();
                if (genre != null && !genre.isEmpty()) {
                    genreCount.merge(genre, 1, Integer::sum);
                }
            });
        }

        // 获取用户已评分的电影
        List<Long> ratedMovies = userRatings.stream()
            .map(RatingEntity::getMovieId)
            .collect(Collectors.toList());

        // 按类型匹配推荐
        List<MovieEntity> candidates = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : genreCount.entrySet()) {
            String genre = entry.getKey();
            candidates.addAll(movieRepository.findByGenreContainingIgnoreCase(genre));
        }

        // 去重并按平均评分排序
        return candidates.stream()
            .filter(m -> !ratedMovies.contains(m.getId()))
            .distinct()
            .sorted((m1, m2) -> {
                Double avg1 = ratingRepository.findAverageScoreByMovieId(m1.getId());
                Double avg2 = ratingRepository.findAverageScoreByMovieId(m2.getId());
                return Double.compare(avg2 != null ? avg2 : 0, avg1 != null ? avg1 : 0);
            })
            .limit(limit)
            .map(MovieEntity::getId)
            .collect(Collectors.toList());
    }

    /**
     * 热门推荐。
     * <p>
     * 基于评分数量和平均分推荐热门电影。
     *
     * @param limit 返回数量限制
     * @return 热门电影列表
     */
    public List<MovieEntity> getPopularMovies(int limit) {
        List<Long> popularMovieIds = ratingRepository.findMostRatedMovies(limit);
        return movieRepository.findAllById(popularMovieIds);
    }

    /**
     * 获取热门电影ID列表。
     *
     * @param limit 限制数量
     * @return 电影ID列表
     */
    public List<Long> getPopularMovieIds(int limit) {
        return ratingRepository.findMostRatedMovies(limit);
    }

    /**
     * 计算两个用户评分的相似度（余弦相似度简化版）。
     *
     * @param user1Ratings 用户1的评分
     * @param user2Ratings 用户2的评分
     * @return 相似度（0-1之间）
     */
    private double calculateSimilarity(Map<Long, Integer> user1Ratings, Map<Long, Integer> user2Ratings) {
        // 找到共同评分的电影
        Set<Long> commonMovies = new HashSet<>(user1Ratings.keySet());
        commonMovies.retainAll(user2Ratings.keySet());

        if (commonMovies.isEmpty()) {
            return 0.0;
        }

        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (Long movieId : commonMovies) {
            int score1 = user1Ratings.get(movieId);
            int score2 = user2Ratings.get(movieId);
            dotProduct += score1 * score2;
        }

        for (int score : user1Ratings.values()) {
            norm1 += score * score;
        }

        for (int score : user2Ratings.values()) {
            norm2 += score * score;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 记录用户行为（用于实时更新推荐）。
     *
     * @param userId   用户ID
     * @param movieId  电影ID
     * @param action   行为类型（VIEW, RATE, LIKE等）
     * @param score    评分（如果有）
     */
    public void recordUserAction(Long userId, Long movieId, String action, Integer score) {
        // 这里可以记录到数据库或消息队列，用于实时更新推荐
        // 简化实现：评分数据已通过RatingController保存到数据库
    }
}
