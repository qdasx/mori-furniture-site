package com.furniture.service;

import com.furniture.config.SiteText;
import com.furniture.entity.Product;
import com.furniture.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 产品服务
 */
@Service
public class ProductService {

    /** 每页数量 */
    public static final int PAGE_SIZE = 9;

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    /** 首页精选 */
    public List<Product> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Product> all = repository.findAllByOrderBySortOrderAscIdAsc();
        if (kw.isEmpty()) {
            return all;
        }
        return all.stream().filter(p -> {
            String storedName = p.getName() == null ? "" : p.getName().toLowerCase();
            String storedMaterial = p.getMaterial() == null ? "" : p.getMaterial().toLowerCase();
            return storedName.contains(kw) || storedMaterial.contains(kw)
                    || SiteText.name(p.getName()).toLowerCase().contains(kw)
                    || SiteText.material(p.getMaterial()).toLowerCase().contains(kw);
        }).toList();
    }

    public List<Product> featured() {
        return repository.findTop6ByFeaturedTrueOrderBySortOrderAsc();
    }

    /** 相关产品推荐 */
    public List<Product> related(Product product) {
        if (product == null || product.getCategory() == null) {
            return List.of();
        }
        return repository.findTop4ByCategoryIdAndIdNot(product.getCategory().getId(), product.getId());
    }

    /**
     * 列表分页查询
     *
     * @param categorySlug 分类 slug，可为空
     * @param sort         排序：default / price_asc / price_desc / newest
     * @param page         页码（从 0 开始）
     */
    public Page<Product> page(String categorySlug, String sort, int page) {
        Sort s = switch (sort == null ? "default" : sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.ASC, "sortOrder").and(Sort.by(Sort.Direction.ASC, "id"));
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, s);
        if (categorySlug == null || categorySlug.isBlank()) {
            return repository.findAll(pageable);
        }
        return repository.findByCategorySlug(categorySlug, pageable);
    }

    public Product findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public long count() {
        return repository.count();
    }

    /** 某分类下的产品数，用于删除分类前的保护检查 */
    public long countByCategory(Long categoryId) {
        return repository.countByCategoryId(categoryId);
    }

    public List<Product> findAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc();
    }

    @Transactional
    public Product save(Product product) {
        return repository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
