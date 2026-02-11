package com.movie.movie.repo;

import com.movie.movie.model.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 分类数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    /**
     * 查找所有一级分类。
     *
     * @return 一级分类列表
     */
    List<CategoryEntity> findByParentIdIsNullAndEnabledTrueOrderBySortOrder();

    /**
     * 查找子分类。
     *
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<CategoryEntity> findByParentIdAndEnabledTrueOrderBySortOrder(Long parentId);

    /**
     * 查找所有启用的分类。
     *
     * @return 分类列表
     */
    List<CategoryEntity> findByEnabledTrueOrderBySortOrder();
}
