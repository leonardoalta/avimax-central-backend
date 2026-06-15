package com.avimax.central.repository;

import com.avimax.central.entity.ExtractorProgramming;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExtractorProgrammingRepository extends JpaRepository<ExtractorProgramming, Long> {
    List<ExtractorProgramming> findByActuatorId(Long actuatorId);
    List<ExtractorProgramming> findByGalponIdAndActiveTrue(Long galponId);
}
