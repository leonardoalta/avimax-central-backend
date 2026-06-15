package com.avimax.central.repository;

import com.avimax.central.entity.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor, Long> {
    List<Sensor> findByGatewayId(Long gatewayId);
    List<Sensor> findByGatewayIdIn(List<Long> gatewayIds);
    Optional<Sensor> findByGatewayIdAndCodigo(Long gatewayId, String codigo);
    Optional<Sensor> findByGatewayIdAndNombre(Long gatewayId, String nombre);
}
