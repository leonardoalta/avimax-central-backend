package com.avimax.central.repository;

import com.avimax.central.entity.BombaProgramming;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BombaProgrammingRepository extends JpaRepository<BombaProgramming, Long> {
    List<BombaProgramming> findByActuatorId(Long actuatorId);
    List<BombaProgramming> findByGalponIdAndActiveTrue(Long galponId);
}
