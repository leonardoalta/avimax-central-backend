package com.avimax.central.repository;

import com.avimax.central.entity.Galpon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GalponRepository extends JpaRepository<Galpon, Long> {
    Optional<Galpon> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
