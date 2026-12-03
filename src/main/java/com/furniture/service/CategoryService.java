package com.furniture.service;

import com.furniture.entity.Category;
import com.furniture.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务
 */
@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> findAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc();
    }

    public Category findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Category findBySlug(String slug) {
        return repository.findBySlug(slug).orElse(null);
    }

    public long count() {
        return repository.count();
    }

    @Transactional
    public Category save(Category category) {
        if (category.getSlug() == null || category.getSlug().isBlank()) {
            category.setSlug("c" + System.currentTimeMillis());
        }
        return repository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
