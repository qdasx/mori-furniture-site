package com.furniture.service;

import com.furniture.entity.SiteSetting;
import com.furniture.repository.SiteSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 站点设置服务：key-value 读写，改完立即生效
 */
@Service
public class SettingService {

    private final SiteSettingRepository repository;

    public SettingService(SiteSettingRepository repository) {
        this.repository = repository;
    }

    /** 读取单个配置，不存在返回空串 */
    public String get(String key) {
        return repository.findById(key).map(SiteSetting::getSettingValue).orElse("");
    }

    /** 读取单个配置，带默认值 */
    public String get(String key, String defaultValue) {
        String v = get(key);
        return (v == null || v.isEmpty()) ? defaultValue : v;
    }

    /** 全部配置，顺序稳定 */
    public Map<String, String> all() {
        Map<String, String> map = new LinkedHashMap<>();
        for (SiteSetting s : repository.findAll()) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    /** 保存单个配置 */
    @Transactional
    public void set(String key, String value) {
        SiteSetting s = repository.findById(key).orElseGet(() -> new SiteSetting(key, ""));
        s.setSettingValue(value == null ? "" : value);
        repository.save(s);
    }

    /** 批量保存 */
    @Transactional
    public void saveAll(Map<String, String> values) {
        values.forEach(this::set);
    }

    /** 仅当缺失时写入默认值，用于兜底 */
    @Transactional
    public void setIfAbsent(String key, String value) {
        if (repository.findById(key).isEmpty()) {
            repository.save(new SiteSetting(key, value));
        }
    }

    /** 所有配置键，供后台遍历 */
    public List<SiteSetting> findAll() {
        return repository.findAll();
    }
}
