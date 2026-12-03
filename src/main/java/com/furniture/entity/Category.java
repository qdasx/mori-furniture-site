package com.furniture.entity;

import jakarta.persistence.*;

/**
 * 产品分类
 */
@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 分类名，如：沙发 */
    @Column(nullable = false, length = 64)
    private String name;

    /** URL 片段，如：sofa */
    @Column(nullable = false, length = 64)
    private String slug;

    /** 排序，越小越靠前 */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /** 封面图 */
    @Column(name = "cover_image", length = 512)
    private String coverImage;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }
}
