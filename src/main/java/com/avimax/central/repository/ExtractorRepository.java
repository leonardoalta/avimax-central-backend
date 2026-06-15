package com.avimax.central.repository;

import com.avimax.central.entity.Extractor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExtractorRepository extends JpaRepository<Extractor, Long> {
    List<Extractor> findByGalponId(Long galponId);
}
