package com.movie.movie.repo;

import com.movie.movie.model.TagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * 标签数据仓库。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Repository
public interface TagRepository extends JpaRepository<TagEntity, Long> {

    Optional<TagEntity> findByName(String name);

    List<TagEntity> findByOrderByUsageCountDesc();
}
