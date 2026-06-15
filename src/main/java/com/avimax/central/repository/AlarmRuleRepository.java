package com.avimax.central.repository;

import com.avimax.central.entity.AlarmRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlarmRuleRepository extends JpaRepository<AlarmRule, Long> {
    List<AlarmRule> findByActiveTrue();
    List<AlarmRule> findByGalponId(Long galponId);
}
