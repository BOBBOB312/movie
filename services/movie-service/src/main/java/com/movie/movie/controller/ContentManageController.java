package com.movie.movie.controller;

import com.movie.movie.dto.CommonResponse;
import com.movie.movie.exception.ForbiddenException;
import com.movie.movie.exception.NotFoundException;
import com.movie.movie.model.*;
import com.movie.movie.repo.*;
import com.movie.movie.security.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 内容管理控制器。
 * <p>
 * 处理分类、标签、剧照、预告片等内容的CRUD操作。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/admin/content")
public class ContentManageController {

    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final MovieStillRepository movieStillRepository;
    private final MovieTrailerRepository movieTrailerRepository;
    private final MovieRepository movieRepository;
    private final JwtParser jwtParser;

    public ContentManageController(CategoryRepository categoryRepository,
                                   TagRepository tagRepository,
                                   MovieStillRepository movieStillRepository,
                                   MovieTrailerRepository movieTrailerRepository,
                                   MovieRepository movieRepository,
                                   JwtParser jwtParser) {
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.movieStillRepository = movieStillRepository;
        this.movieTrailerRepository = movieTrailerRepository;
        this.movieRepository = movieRepository;
        this.jwtParser = jwtParser;
    }

    // ========== 分类管理 ==========

    /**
     * 创建分类。
     *
     * @param auth Authorization请求头
     * @param body 请求体
     * @return 创建的分类
     */
    @PostMapping("/categories")
    public CommonResponse<CategoryEntity> createCategory(
            @RequestHeader("Authorization") String auth,
            @RequestBody Map<String, Object> body) {
        requireAdmin(auth);

        CategoryEntity category = new CategoryEntity();
        category.setName((String) body.get("name"));
        category.setDescription((String) body.get("description"));
        if (body.get("parentId") != null) {
            category.setParentId(Long.valueOf(body.get("parentId").toString()));
        }
        if (body.get("sortOrder") != null) {
            category.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
        }

        return CommonResponse.ok(categoryRepository.save(category));
    }

    /**
     * 获取分类树。
     *
     * @return 分类树结构
     */
    @GetMapping("/categories")
    public CommonResponse<List<Map<String, Object>>> getCategories() {
        List<CategoryEntity> allCategories = categoryRepository.findByEnabledTrueOrderBySortOrder();

        // 构建树形结构
        Map<Long, Map<String, Object>> categoryMap = new HashMap<>();
        List<Map<String, Object>> rootCategories = new ArrayList<>();

        for (CategoryEntity cat : allCategories) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", cat.getId());
            map.put("name", cat.getName());
            map.put("description", cat.getDescription());
            map.put("sortOrder", cat.getSortOrder());
            map.put("children", new ArrayList<>());
            categoryMap.put(cat.getId(), map);
        }

        for (CategoryEntity cat : allCategories) {
            Map<String, Object> map = categoryMap.get(cat.getId());
            if (cat.getParentId() == null) {
                rootCategories.add(map);
            } else {
                Map<String, Object> parent = categoryMap.get(cat.getParentId());
                if (parent != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                    children.add(map);
                }
            }
        }

        return CommonResponse.ok(rootCategories);
    }

    /**
     * 更新分类。
     */
    @PutMapping("/categories/{id}")
    public CommonResponse<CategoryEntity> updateCategory(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        requireAdmin(auth);

        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("category not found"));

        if (body.get("name") != null) category.setName((String) body.get("name"));
        if (body.get("description") != null) category.setDescription((String) body.get("description"));
        if (body.get("sortOrder") != null) {
            category.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
        }
        if (body.get("enabled") != null) {
            category.setEnabled((Boolean) body.get("enabled"));
        }

        return CommonResponse.ok(categoryRepository.save(category));
    }

    // ========== 标签管理 ==========

    /**
     * 创建标签。
     */
    @PostMapping("/tags")
    public CommonResponse<TagEntity> createTag(
            @RequestHeader("Authorization") String auth,
            @RequestBody Map<String, String> body) {
        requireAdmin(auth);

        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return CommonResponse.fail("tag name is required");
        }

        // 检查是否已存在
        if (tagRepository.findByName(name).isPresent()) {
            return CommonResponse.fail("tag already exists");
        }

        TagEntity tag = new TagEntity();
        tag.setName(name.trim());

        return CommonResponse.ok(tagRepository.save(tag));
    }

    /**
     * 获取所有标签。
     */
    @GetMapping("/tags")
    public CommonResponse<List<TagEntity>> getTags() {
        return CommonResponse.ok(tagRepository.findByOrderByUsageCountDesc());
    }

    // ========== 剧照管理 ==========

    /**
     * 添加剧照。
     */
    @PostMapping("/movies/{movieId}/stills")
    public CommonResponse<MovieStillEntity> addStill(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long movieId,
            @RequestBody Map<String, Object> body) {
        requireAdmin(auth);

        movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("movie not found"));

        MovieStillEntity still = new MovieStillEntity();
        still.setMovieId(movieId);
        still.setImageUrl((String) body.get("imageUrl"));
        still.setDescription((String) body.get("description"));
        if (body.get("sortOrder") != null) {
            still.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
        }

        return CommonResponse.ok(movieStillRepository.save(still));
    }

    /**
     * 获取电影剧照。
     */
    @GetMapping("/movies/{movieId}/stills")
    public CommonResponse<List<MovieStillEntity>> getStills(@PathVariable Long movieId) {
        return CommonResponse.ok(movieStillRepository.findByMovieIdOrderBySortOrderAsc(movieId));
    }

    /**
     * 删除剧照。
     */
    @DeleteMapping("/stills/{id}")
    public CommonResponse<String> deleteStill(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long id) {
        requireAdmin(auth);

        movieStillRepository.deleteById(id);
        return CommonResponse.ok("deleted");
    }

    // ========== 预告片管理 ==========

    /**
     * 添加预告片。
     */
    @PostMapping("/movies/{movieId}/trailers")
    public CommonResponse<MovieTrailerEntity> addTrailer(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long movieId,
            @RequestBody Map<String, Object> body) {
        requireAdmin(auth);

        movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("movie not found"));

        MovieTrailerEntity trailer = new MovieTrailerEntity();
        trailer.setMovieId(movieId);
        trailer.setTitle((String) body.get("title"));
        trailer.setVideoUrl((String) body.get("videoUrl"));
        trailer.setCoverUrl((String) body.get("coverUrl"));
        if (body.get("duration") != null) {
            trailer.setDuration(Integer.valueOf(body.get("duration").toString()));
        }
        if (body.get("sortOrder") != null) {
            trailer.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
        }

        return CommonResponse.ok(movieTrailerRepository.save(trailer));
    }

    /**
     * 获取电影预告片。
     */
    @GetMapping("/movies/{movieId}/trailers")
    public CommonResponse<List<MovieTrailerEntity>> getTrailers(@PathVariable Long movieId) {
        return CommonResponse.ok(movieTrailerRepository.findByMovieIdOrderBySortOrderAsc(movieId));
    }

    /**
     * 删除预告片。
     */
    @DeleteMapping("/trailers/{id}")
    public CommonResponse<String> deleteTrailer(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long id) {
        requireAdmin(auth);

        movieTrailerRepository.deleteById(id);
        return CommonResponse.ok("deleted");
    }

    // ========== 辅助方法 ==========

    private void requireAdmin(String auth) {
        Claims claims = jwtParser.parseBearer(auth);
        String role = claims.get("role", String.class);
        if (!"ROLE_ADMIN".equals(role) && !"ADMIN".equals(role)) {
            throw new ForbiddenException("admin role required");
        }
    }
}
