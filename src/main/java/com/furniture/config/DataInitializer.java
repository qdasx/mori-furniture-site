package com.furniture.config;

import com.furniture.service.SettingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 启动兜底：若 site_setting 表缺少默认键则补齐（产品/分类由 data.sql 初始化）
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SettingService settingService;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(SettingService settingService, JdbcTemplate jdbcTemplate) {
        this.settingService = settingService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        Map.ofEntries(
                Map.entry("site_name", "MORI 家具"),
                Map.entry("site_logo_text", "MORI 家具"),
                Map.entry("hero_slogan", "木作 · 日常\n一把椅子，用一个十年回答"),
                Map.entry("story_title", "关于一把椅子的十年"),
                Map.entry("story_content", "2016 年我们在宁波湾的一间车库里开始做椅子。\n没有投资，没有展厅，只有一台带锯和两把刨子。\n到今天，店里卖得最好的仍是那一把弧光餐椅 ——\n它没有变，变的是坐在它上面的人。"),
                Map.entry("wallpaper_home", "https://images.unsplash.com/photo-1583847268964-b28dc8f51f92?w=1920&q=80"),
                Map.entry("wallpaper_products", "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=1600&q=80"),
                Map.entry("wallpaper_about", "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=1600&q=80"),
                Map.entry("wallpaper_contact", "https://images.unsplash.com/photo-1618220179428-22790b461013?w=1600&q=80"),
                Map.entry("footer_address", "浙江省宁波市北仑区柴桥街道 88 号 · MORI 工坊"),
                Map.entry("footer_phone", "0574-8888 6666"),
                Map.entry("footer_email", "hello@mori-furniture.cn"),
                Map.entry("footer_icp", "浙ICP备2026000000号-1"),
                // 全站悬浮咨询按钮配置
                Map.entry("contact_phone", "0574-8888 6666"),
                Map.entry("contact_wechat", "mori_furniture"),
                Map.entry("contact_wechat_qr", "/images/wechat-qr.png"),
                // 首页定制流程配置
                Map.entry("process_step1_title", "挑选款式"),
                Map.entry("process_step1_desc", "从产品库里挑选心仪的款式"),
                Map.entry("process_step2_title", "联系咨询"),
                Map.entry("process_step2_desc", "留下联系方式，工坊一对一解答"),
                Map.entry("process_step3_title", "确认尺寸材质"),
                Map.entry("process_step3_desc", "确认尺寸、材质与细节定制方案"),
                Map.entry("process_step4_title", "下单生产"),
                Map.entry("process_step4_desc", "确认后下单，进入手工生产周期"),
                Map.entry("process_step5_title", "送货上门"),
                Map.entry("process_step5_desc", "完成打包配送，安全送货上门")
        ).forEach(settingService::setIfAbsent);
        // data.sql 用显式 id 播种，H2 自增序列不会自动跟进；同步一次避免新增时主键冲突
        syncIdentity("category");
        syncIdentity("product");
        syncIdentity("banner");
        syncIdentity("inquiry");
        log.info("站点默认设置检查完成");
    }

    /** 让自增列从当前最大 id 之后继续，避免 data.sql 显式 id 导致的 23505 主键冲突 */
    private void syncIdentity(String table) {
        try {
            Long max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM " + table, Long.class);
            long next = (max == null ? 0L : max) + 1L;
            jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN id RESTART WITH " + next);
        } catch (Exception e) {
            log.warn("同步 {} 自增序列失败：{}", table, e.getMessage());
        }
    }
}