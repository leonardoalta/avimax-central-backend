package com.avimax.central.repository;

import com.avimax.central.entity.AlarmEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlarmEventRepository extends JpaRepository<AlarmEvent, Long> {
    List<AlarmEvent> findByAlarmIdOrderByEventAtDesc(Long alarmId);
}
