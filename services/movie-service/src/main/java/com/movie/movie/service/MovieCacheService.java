package com.movie.movie.service;

import com.movie.movie.model.MovieEntity;
import com.movie.movie.repo.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电影缓存服务。
 * <p>
 * 提供带缓存的电影查询功能。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Service
public class MovieCacheService {

    private static final Logger log = LoggerFactory.getLogger(MovieCacheService.class);

    private final MovieRepository movieRepository;

    public MovieCacheService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    /**
     * 获取电影详情（带缓存）。
     *
     * @param id 电影ID
     * @return 电影详情
     */
    @Cacheable(value = "movie", key = "#id")
    public MovieEntity getMovieById(Long id) {
        log.info("Cache miss: fetching movie {} from database", id);
        return movieRepository.findById(id).orElse(null);
    }

    /**
     * 更新电影（更新缓存）。
     *
     * @param movie 电影
     * @return 更新后的电影
     */
    @Caching(
        put = @CachePut(value = "movie", key = "#movie.id"),
        evict = @CacheEvict(value = "movies", allEntries = true)
    )
    public MovieEntity updateMovie(MovieEntity movie) {
        log.info("Updating movie {} and clearing cache", movie.getId());
        return movieRepository.save(movie);
    }

    /**
     * 删除电影（清除缓存）。
     *
     * @param id 电影ID
     */
    @Caching(
        evict = {
            @CacheEvict(value = "movie", key = "#id"),
            @CacheEvict(value = "movies", allEntries = true)
        }
    )
    public void deleteMovie(Long id) {
        log.info("Deleting movie {} and clearing cache", id);
        movieRepository.deleteById(id);
    }

    /**
     * 清除所有电影缓存。
     */
    @CacheEvict(value = {"movies", "movie", "popular"}, allEntries = true)
    public void clearAllCache() {
        log.info("Clearing all movie caches");
    }
}
