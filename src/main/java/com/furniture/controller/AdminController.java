package com.furniture.controller;

import com.furniture.config.AdminInterceptor;
import com.furniture.entity.Category;
import com.furniture.entity.Product;
import com.furniture.service.CategoryService;
import com.furniture.service.FileStorageService;
import com.furniture.service.InquiryService;
import com.furniture.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

/**
 * 后台管理：登录、仪表盘、产品、分类、咨询
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Value("${app.admin.username}")
    private String adminUser;

    @Value("${app.admin.password}")
    private String adminPassword;

    private final ProductService productService;
    private final CategoryService categoryService;
    private final InquiryService inquiryService;
    private final FileStorageService fileStorageService;

    public AdminController(ProductService productService, CategoryService categoryService,
                           InquiryService inquiryService, FileStorageService fileStorageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.inquiryService = inquiryService;
        this.fileStorageService = fileStorageService;
    }

    /* ================= 登录 ================= */

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        if (adminUser.equals(username) && adminPassword.equals(password)) {
            session.setAttribute(AdminInterceptor.SESSION_KEY, username);
            return "redirect:/admin";
        }
        model.addAttribute("error", "账号或密码不正确");
        return "admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    /* ================= 仪表盘 ================= */

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("productCount", productService.count());
        model.addAttribute("categoryCount", categoryService.count());
        model.addAttribute("inquiryCount", inquiryService.count());
        model.addAttribute("unhandledCount", inquiryService.findAll().stream()
                .filter(i -> !Boolean.TRUE.equals(i.getHandled())).count());
        return "admin/dashboard";
    }

    /* ================= 产品管理 ================= */

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/products";
    }

    /** 编辑页（查询参数形式，保留兼容） */
    @GetMapping("/product-edit")
    public String productEdit(@RequestParam(required = false) Long id, Model model) {
        return productEditView(id, model);
    }

    /** 编辑页（RESTful 路径） */
    @GetMapping("/products/edit/{id}")
    public String productEditPath(@PathVariable Long id, Model model) {
        return productEditView(id, model);
    }

    /** 新增页 */
    @GetMapping("/products/new")
    public String productNew(Model model) {
        return productEditView(null, model);
    }

    /** 公共：装载产品编辑页数据，product 为 null 时兜底 new Product() */
    private String productEditView(Long id, Model model) {
        Product product = id == null ? new Product() : productService.findById(id);
        if (product == null) {
            return "redirect:/admin/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-edit";
    }

    @PostMapping("/products/save")
    public String productSave(@RequestParam(required = false) Long id,
                              @RequestParam String name,
                              @RequestParam Long categoryId,
                              @RequestParam BigDecimal price,
                              @RequestParam(required = false) String material,
                              @RequestParam(required = false) String dimension,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) String coverImage,
                              @RequestParam(required = false) MultipartFile coverFile,
                              @RequestParam(defaultValue = "false") boolean featured,
                              @RequestParam(defaultValue = "0") int sortOrder) {
        Product product = id == null ? new Product() : productService.findById(id);
        if (product == null) {
            return "redirect:/admin/products";
        }
        product.setName(name);
        Category category = categoryService.findById(categoryId);
        product.setCategory(category);
        product.setPrice(price);
        product.setMaterial(material);
        product.setDimension(dimension);
        product.setDescription(description);
        // 上传了新文件则用新文件，否则保留填写的 URL
        String stored = fileStorageService.store(coverFile);
        if (stored != null) {
            product.setCoverImage(stored);
        } else if (coverImage != null && !coverImage.isBlank()) {
            product.setCoverImage(coverImage.trim());
        }
        product.setFeatured(featured);
        product.setSortOrder(sortOrder);
        productService.save(product);
        return "redirect:/admin/products";
    }

    @PostMapping("/products/delete")
    public String productDelete(@RequestParam Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }

    /* ================= 分类管理 ================= */

    /** 既展示列表，也支持 ?id= 进入编辑态（表单预填） */
    @GetMapping("/categories")
    public String categories(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            model.addAttribute("category", categoryService.findById(id));
        }
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String categorySave(@RequestParam(required = false) Long id,
                               @RequestParam String name,
                               @RequestParam String slug,
                               @RequestParam(defaultValue = "0") int sortOrder,
                               @RequestParam(required = false) String coverImage,
                               @RequestParam(required = false) MultipartFile coverFile) {
        Category category = id == null ? new Category() : categoryService.findById(id);
        if (category == null) {
            return "redirect:/admin/categories";
        }
        category.setName(name);
        category.setSlug(slug);
        category.setSortOrder(sortOrder);
        String stored = fileStorageService.store(coverFile);
        if (stored != null) {
            category.setCoverImage(stored);
        } else if (coverImage != null && !coverImage.isBlank()) {
            category.setCoverImage(coverImage.trim());
        }
        categoryService.save(category);
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete")
    public String categoryDelete(@RequestParam Long id, Model model) {
        // 分类下还有产品时不允许删除，避免外键冲突
        if (productService.countByCategory(id) > 0) {
            model.addAttribute("error", "该分类下还有 " + productService.countByCategory(id) + " 个产品，请先移走或删除这些产品。");
            model.addAttribute("categories", categoryService.findAll());
            return "admin/categories";
        }
        categoryService.delete(id);
        return "redirect:/admin/categories";
    }

    /* ================= 咨询管理 ================= */

    @GetMapping("/inquiries")
    public String inquiries(Model model) {
        // 时间在服务端格式化，避免模板里依赖 #temporals
        java.util.List<com.furniture.entity.Inquiry> list = inquiryService.findAll();
        for (com.furniture.entity.Inquiry inq : list) {
            inq.setCreatedAtText(inq.getCreatedAt() == null ? ""
                    : inq.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        model.addAttribute("inquiries", list);
        return "admin/inquiries";
    }

    @PostMapping("/inquiries/handle")
    public String inquiryHandle(@RequestParam Long id) {
        inquiryService.markHandled(id);
        return "redirect:/admin/inquiries";
    }

    @PostMapping("/inquiries/delete")
    public String inquiryDelete(@RequestParam Long id) {
        inquiryService.delete(id);
        return "redirect:/admin/inquiries";
    }
}