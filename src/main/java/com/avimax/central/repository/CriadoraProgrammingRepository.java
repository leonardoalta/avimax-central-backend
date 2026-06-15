package com.avimax.central.repository;

import com.avimax.central.entity.CriadoraProgramming;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CriadoraProgrammingRepository extends JpaRepository<CriadoraProgramming, Long> {
    List<CriadoraProgramming> findByActuatorId(Long actuatorId);
    List<CriadoraProgramming> findByGalponIdAndActiveTrue(Long galponId);
}
