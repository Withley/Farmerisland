package com.farmerisland.repository;

import com.farmerisland.domain.entity.EcoReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EcoReportRepository extends JpaRepository<EcoReport, Long> {
    List<EcoReport> findByProductId(Long productId);
}
