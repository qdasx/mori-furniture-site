package com.furniture.repository;

import com.furniture.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 轮播图数据访问
 */
public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findAllByOrderBySortOrderAscIdAsc();

    List<Banner> findByActiveTrueOrderBySortOrderAscIdAsc();
}
