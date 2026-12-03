package com.furniture.config;

import com.furniture.service.SettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

/**
 * 全局模型：把站点设置注入所有页面，后台改完前台立即生效
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private SettingService settingService;

    @ModelAttribute("settings")
    public Map<String, String> settings() {
        return settingService.all();
    }
}