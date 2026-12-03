package com.furniture.service;

import com.furniture.entity.Inquiry;
import com.furniture.repository.InquiryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 咨询记录服务
 */
@Service
public class InquiryService {

    private final InquiryRepository repository;

    public InquiryService(InquiryRepository repository) {
        this.repository = repository;
    }

    public List<Inquiry> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public long count() {
        return repository.count();
    }

    @Transactional
    public Inquiry save(Inquiry inquiry) {
        inquiry.setCreatedAt(LocalDateTime.now());
        return repository.save(inquiry);
    }

    @Transactional
    public void markHandled(Long id) {
        repository.findById(id).ifPresent(i -> {
            i.setHandled(true);
            repository.save(i);
        });
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
