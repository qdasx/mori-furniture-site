package com.furniture.repository;

import com.furniture.entity.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 站点设置数据访问
 */
public interface SiteSettingRepository extends JpaRepository<SiteSetting, String> {
}
