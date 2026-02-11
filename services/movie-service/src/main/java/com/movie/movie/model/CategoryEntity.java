package com.movie.movie.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 电影分类实体。
 * <p>
 * 支持多级分类，parentId 为空表示一级分类。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Entity
@Table(name = "categories")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 父分类ID，null表示一级分类
     */
    private Long parentId;

    /**
     * 排序序号
     */
    private Integer sortOrder = 0;

    /**
     * 是否启用
     */
    private Boolean enabled = true;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
