package com.furniture.repository;

import com.furniture.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 产品数据访问
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** 按分类 slug 分页 */
    Page<Product> findByCategorySlug(String slug, Pageable pageable);

    /** 首页精选 */
    List<Product> findTop6ByFeaturedTrueOrderBySortOrderAsc();

    /** 同分类相关产品（排除自身） */
    List<Product> findTop4ByCategoryIdAndIdNot(Long categoryId, Long id);

    /** 某分类下的产品数 */
    long countByCategoryId(Long categoryId);

    List<Product> findAllByOrderBySortOrderAscIdAsc();

    /** 名称或材质包含关键字的产品（搜索用） */
    List<Product> findByNameContainingIgnoreCaseOrMaterialContainingIgnoreCaseOrderBySortOrderAscIdAsc(String name, String material);
}
