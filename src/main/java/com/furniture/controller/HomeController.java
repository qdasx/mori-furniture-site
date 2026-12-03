package com.furniture.controller;

import com.furniture.service.BannerService;
import com.furniture.service.CategoryService;
import com.furniture.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页
 */
@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BannerService bannerService;

    public HomeController(ProductService productService, CategoryService categoryService,
                          BannerService bannerService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.bannerService = bannerService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("featured", productService.featured());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("banners", bannerService.active());
        return "front/index";
    }

    /** 关于页：内容来自 SiteSetting */
    @GetMapping("/about")
    public String about() {
        return "front/about";
    }

    /** 联系页：内容来自 SiteSetting + 留言表单 */
    @GetMapping("/contact")
    public String contact() {
        return "front/contact";
    }
}