package com.avimax.central.service;

import com.avimax.central.entity.Flock;
import com.avimax.central.enums.FlockStatus;
import com.avimax.central.repository.FlockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FlockService {
    private final FlockRepository flockRepository;

    public FlockService(FlockRepository flockRepository) {
        this.flockRepository = flockRepository;
    }

    public Flock create(Long galponId, Flock f) {
        if (f.getMaleCount() != null && f.getFemaleCount() != null) {
            int total = f.getMaleCount() + f.getFemaleCount();
            if (f.getTotalBirds() == null) f.setTotalBirds(total);
            if (f.getTotalBirds() != total) throw new IllegalArgumentException("total_birds must equal male+female");
        }
        Optional<Flock> active = flockRepository.findByGalponIdAndStatus(galponId, FlockStatus.ACTIVE);
        if (active.isPresent()) throw new IllegalStateException("There is already an ACTIVE flock for this galpon");
        f.setGalponId(galponId);
        f.setStatus(FlockStatus.ACTIVE);
        f.setStartedAt(OffsetDateTime.now());
        return flockRepository.save(f);
    }

    public Optional<Flock> getActiveByGalpon(Long galponId) {
        return flockRepository.findByGalponIdAndStatus(galponId, FlockStatus.ACTIVE);
    }

    public List<Flock> listByGalpon(Long galponId) {
        return flockRepository.findByGalponIdOrderByStartedAtDesc(galponId);
    }

    public Flock close(Long galponId, Long flockId) {
        Flock flock = flockRepository.findById(flockId).orElseThrow();
        if (!flock.getGalponId().equals(galponId)) throw new IllegalArgumentException("Flock does not belong to galpon");
        flock.setStatus(FlockStatus.CLOSED);
        flock.setEndedAt(OffsetDateTime.now());
        return flockRepository.save(flock);
    }
}
