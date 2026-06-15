package com.avimax.central.repository;

import com.avimax.central.entity.Alarm;
import com.avimax.central.enums.AlarmStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlarmRepository extends JpaRepository<Alarm, Long> {
    List<Alarm> findByGalponIdOrderByActivatedAtDesc(Long galponId);
    List<Alarm> findByStatusOrderByActivatedAtDesc(AlarmStatus status);
    Optional<Alarm> findByRuleIdAndGalponIdAndStatus(Long ruleId, Long galponId, AlarmStatus status);
}
