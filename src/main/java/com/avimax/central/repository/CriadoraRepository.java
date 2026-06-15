package com.avimax.central.repository;

import com.avimax.central.entity.Criadora;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CriadoraRepository extends JpaRepository<Criadora, Long> {
    List<Criadora> findByGalponId(Long galponId);
}
