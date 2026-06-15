package com.avimax.central.repository;

import com.avimax.central.entity.Gateway;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GatewayRepository extends JpaRepository<Gateway, Long> {
    List<Gateway> findByGalponId(Long galponId);
    Optional<Gateway> findByGatewayCode(String gatewayCode);
    boolean existsByGatewayCode(String gatewayCode);
}
