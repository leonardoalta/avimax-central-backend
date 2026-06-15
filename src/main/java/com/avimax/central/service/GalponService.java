package com.avimax.central.service;

import com.avimax.central.entity.Galpon;
import com.avimax.central.repository.GalponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GalponService {
    private final GalponRepository galponRepository;

    public GalponService(GalponRepository galponRepository) {
        this.galponRepository = galponRepository;
    }

    public List<Galpon> findAll() {
        return galponRepository.findAll();
    }

    public Galpon create(Galpon g) {
        g.setCreatedAt(OffsetDateTime.now());
        return galponRepository.save(g);
    }

    public Optional<Galpon> findById(Long id) {
        return galponRepository.findById(id);
    }
}
