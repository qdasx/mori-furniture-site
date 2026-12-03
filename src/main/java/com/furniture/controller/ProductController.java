package com.furniture.controller;

import com.furniture.entity.Category;
import com.furniture.entity.Inquiry;
import com.furniture.config.SiteText;
import com.furniture.entity.Product;
import com.furniture.service.CategoryService;
import com.furniture.service.InquiryService;
import com.furniture.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 产品列表 / 详情 / 咨询提交
 */
@Controller
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final InquiryService inquiryService;

    public ProductController(ProductService productService, CategoryService categoryService,
                             InquiryService inquiryService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.inquiryService = inquiryService;
    }

    /**
     * 全部产品列表，支持 ?category= &sort= &page=
     */
    @GetMapping("/products")
    public String products(@RequestParam(required = false) String category,
                           @RequestParam(required = false) String sort,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<Product> result = productService.page(category, sort == null ? "default" : sort, page);
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("products", productService.search(keyword));
            model.addAttribute("totalPages", 1);
            model.addAttribute("currentPage", 0);
        } else {
            model.addAttribute("products", result.getContent());
            model.addAttribute("totalPages", result.getTotalPages());
            model.addAttribute("currentPage", page);
        }
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("currentCategory", category == null ? "" : category);
        model.addAttribute("sort", sort == null ? "default" : sort);
        model.addAttribute("categories", categoryService.findAll());
        return "front/products";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("related", productService.related(product));
        // 弹窗咨询默认带上的产品名与返回地址
        model.addAttribute("productName", SiteText.name(product.getName()));
        model.addAttribute("inquiryBack", "/product/" + product.getId());
        return "front/product-detail";
    }

    /** 前台咨询表单提交 */
    @PostMapping("/inquiry")
    public String inquiry(@RequestParam String name,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) String email,
                          @RequestParam(required = false) String productName,
                          @RequestParam(required = false) String message,
                          @RequestParam(required = false) String back) {
        Inquiry inquiry = new Inquiry();
        inquiry.setName(name);
        inquiry.setPhone(phone);
        inquiry.setEmail(email);
        inquiry.setProductName(productName);
        inquiry.setMessage(message);
        inquiryService.save(inquiry);
        String target = (back == null || back.isBlank()) ? "/contact" : back;
        return "redirect:" + target + "?ok=1";
    }
}