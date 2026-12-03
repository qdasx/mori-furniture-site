package com.furniture.service;

import com.furniture.entity.Banner;
import com.furniture.repository.BannerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 轮播图服务
 */
@Service
public class BannerService {

    private final BannerRepository repository;

    public BannerService(BannerRepository repository) {
        this.repository = repository;
    }

    public List<Banner> active() {
        return repository.findByActiveTrueOrderBySortOrderAscIdAsc();
    }

    public List<Banner> findAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc();
    }

    public Banner findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Banner save(Banner banner) {
        return repository.save(banner);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
