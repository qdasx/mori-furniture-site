package com.furniture.controller;

import com.furniture.entity.Category;
import com.furniture.entity.Product;
import com.furniture.service.CategoryService;
import com.furniture.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 分类相关页面
 */
@Controller
public class CategoryController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoryController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    /** 分类总览页 */
    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("showAll", true);
        return "front/category";
    }

    /** 单个分类下产品列表 */
    @GetMapping("/category/{slug}")
    public String category(@PathVariable String slug,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Category category = categoryService.findBySlug(slug);
        if (category == null) {
            return "redirect:/categories";
        }
        Page<Product> result = productService.page(slug, "default", page);
        model.addAttribute("category", category);
        model.addAttribute("products", result.getContent());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("currentPage", page);
        model.addAttribute("showAll", false);
        return "front/category";
    }
}