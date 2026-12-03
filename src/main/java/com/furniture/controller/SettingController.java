package com.furniture.controller;

import com.furniture.entity.Banner;
import com.furniture.service.BannerService;
import com.furniture.service.FileStorageService;
import com.furniture.service.SettingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 后台管理：网站设置、首页壁纸、轮播图
 */
@Controller
@RequestMapping("/admin")
public class SettingController {

    private final SettingService settingService;
    private final BannerService bannerService;
    private final FileStorageService fileStorageService;

    public SettingController(SettingService settingService, BannerService bannerService,
                             FileStorageService fileStorageService) {
        this.settingService = settingService;
        this.bannerService = bannerService;
        this.fileStorageService = fileStorageService;
    }

    /* ================= 网站设置（重点） ================= */

    @GetMapping("/settings")
    public String settings(Model model) {
        // 各字段名与 SiteSetting key 一一对应，模板里直接遍历
        model.addAttribute("settingKeys", java.util.List.of(
                "site_name", "site_logo_text",
                "wallpaper_home", "wallpaper_products", "wallpaper_about", "wallpaper_contact",
                "hero_slogan", "story_title", "story_content",
                "contact_phone", "contact_wechat", "contact_wechat_qr",
                "process_step1_title", "process_step1_desc",
                "process_step2_title", "process_step2_desc",
                "process_step3_title", "process_step3_desc",
                "process_step4_title", "process_step4_desc",
                "process_step5_title", "process_step5_desc",
                "footer_address", "footer_phone", "footer_email", "footer_icp"));
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@RequestParam Map<String, String> params,
                               @RequestParam(name = "wallpaper_home_file", required = false) MultipartFile homeFile,
                               @RequestParam(name = "wallpaper_products_file", required = false) MultipartFile productsFile,
                               @RequestParam(name = "wallpaper_about_file", required = false) MultipartFile aboutFile,
                               @RequestParam(name = "wallpaper_contact_file", required = false) MultipartFile contactFile) {
        // 表单字段名与 SiteSetting key 同名，直接整体写入
        Map<String, String> values = new HashMap<>();
        for (String key : params.keySet()) {
            if (!key.startsWith("_")) {
                values.put(key, params.get(key));
            }
        }
        // 选了壁纸文件则上传并覆盖对应 key
        putUploaded(values, "wallpaper_home", homeFile);
        putUploaded(values, "wallpaper_products", productsFile);
        putUploaded(values, "wallpaper_about", aboutFile);
        putUploaded(values, "wallpaper_contact", contactFile);
        settingService.saveAll(values);
        return "redirect:/admin/settings?saved=1";
    }

    /** 若传了图片文件，把它的访问路径写进设置 */
    private void putUploaded(Map<String, String> values, String key, MultipartFile file) {
        String stored = fileStorageService.store(file);
        if (stored != null) {
            values.put(key, stored);
        }
    }

    /* ================= 轮播图管理 ================= */

    /** 既展示列表，也支持 ?id= 进入编辑态（表单预填） */
    @GetMapping("/banners")
    public String banners(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            model.addAttribute("banner", bannerService.findById(id));
        }
        model.addAttribute("banners", bannerService.findAll());
        return "admin/banners";
    }

    @PostMapping("/banners/save")
    public String bannerSave(@RequestParam(required = false) Long id,
                             @RequestParam(required = false) String title,
                             @RequestParam(required = false) String subtitle,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(required = false) MultipartFile imageFile,
                             @RequestParam(required = false) String linkUrl,
                             @RequestParam(defaultValue = "0") int sortOrder,
                             @RequestParam(defaultValue = "true") boolean active) {
        Banner banner = id == null ? new Banner() : bannerService.findById(id);
        if (banner == null) {
            return "redirect:/admin/banners";
        }
        banner.setTitle(title);
        banner.setSubtitle(subtitle);
        banner.setLinkUrl(linkUrl);
        banner.setSortOrder(sortOrder);
        banner.setActive(active);
        String stored = fileStorageService.store(imageFile);
        if (stored != null) {
            banner.setImageUrl(stored);
        } else if (imageUrl != null && !imageUrl.isBlank()) {
            banner.setImageUrl(imageUrl.trim());
        }
        bannerService.save(banner);
        return "redirect:/admin/banners";
    }

    @PostMapping("/banners/delete")
    public String bannerDelete(@RequestParam Long id) {
        bannerService.delete(id);
        return "redirect:/admin/banners";
    }
}