package com.avimax.central.repository;

import com.avimax.central.entity.Flock;
import com.avimax.central.enums.FlockStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FlockRepository extends JpaRepository<Flock, Long> {
    Optional<Flock> findByGalponIdAndStatus(Long galponId, FlockStatus status);
    List<Flock> findByGalponIdOrderByStartedAtDesc(Long galponId);
}
