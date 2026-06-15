package com.avimax.central.repository;

import com.avimax.central.entity.UserGalponAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserGalponAccessRepository extends JpaRepository<UserGalponAccess, Long> {
    List<UserGalponAccess> findByUserId(Long userId);
}
