package com.avimax.central.repository;

import com.avimax.central.entity.Bomba;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BombaRepository extends JpaRepository<Bomba, Long> {
    List<Bomba> findByGalponId(Long galponId);
}
