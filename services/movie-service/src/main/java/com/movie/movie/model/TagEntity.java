package com.movie.movie.model;

import jakarta.persistence.*;

/**
 * 电影标签实体。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Entity
@Table(name = "tags")
public class TagEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /**
     * 使用次数（热门程度）
     */
    private Integer usageCount = 0;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getUsageCount() { return usageCount; }
    public void setUsageCount(Integer usageCount) { this.usageCount = usageCount; }
}
