package com.furniture.repository;

import com.furniture.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 咨询数据访问
 */
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findAllByOrderByCreatedAtDesc();
}
