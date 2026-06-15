package com.avimax.central.service;

import com.avimax.central.dto.GatewayRequestDto;
import com.avimax.central.dto.GatewayResponseDto;
import com.avimax.central.entity.Galpon;
import com.avimax.central.entity.Gateway;
import com.avimax.central.enums.GatewayEstado;
import com.avimax.central.repository.GatewayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class GatewayService {
    private final GatewayRepository gatewayRepository;
    private final GalponService galponService;

    public GatewayService(GatewayRepository gatewayRepository, GalponService galponService) {
        this.gatewayRepository = gatewayRepository;
        this.galponService = galponService;
    }

    public List<GatewayResponseDto> findAll() {
        return gatewayRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public GatewayResponseDto create(GatewayRequestDto dto) {
        Galpon galpon = galponService.findById(dto.getGalponId())
                .orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        gatewayRepository.findByGatewayCode(dto.getGatewayCode()).ifPresent(g -> {
            throw new IllegalArgumentException("gateway_code already exists");
        });
        Gateway gateway = Gateway.builder()
                .galponId(galpon.getId())
                .gatewayCode(dto.getGatewayCode())
                .nombre(dto.getNombre())
                .tipo(dto.getTipo())
                .ipAddress(dto.getIpAddress())
                .estado(dto.getEstado() == null ? GatewayEstado.SIN_DATOS : dto.getEstado())
                .createdAt(OffsetDateTime.now())
                .ultimaConexion(null)
                .build();
        return toDto(gatewayRepository.save(gateway));
    }

    public GatewayResponseDto update(Long id, GatewayRequestDto dto) {
        Gateway gateway = gatewayRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
        galponService.findById(dto.getGalponId())
                .orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        gatewayRepository.findByGatewayCode(dto.getGatewayCode())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new IllegalArgumentException("gateway_code already exists"); });
        gateway.setGalponId(dto.getGalponId());
        gateway.setGatewayCode(dto.getGatewayCode());
        gateway.setNombre(dto.getNombre());
        gateway.setTipo(dto.getTipo());
        gateway.setIpAddress(dto.getIpAddress());
        gateway.setEstado(dto.getEstado() == null ? gateway.getEstado() : dto.getEstado());
        return toDto(gatewayRepository.save(gateway));
    }

    public GatewayResponseDto get(Long id) {
        return gatewayRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
    }

    public List<GatewayResponseDto> findByGalpon(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        return gatewayRepository.findByGalponId(galponId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public Gateway updateHeartbeat(Long gatewayId, GatewayEstado estado) {
        Gateway gateway = gatewayRepository.findById(gatewayId)
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
        gateway.setEstado(estado == null ? GatewayEstado.CONECTADO : estado);
        gateway.setUltimaConexion(OffsetDateTime.now());
        return gatewayRepository.save(gateway);
    }

    public Gateway setConnected(Gateway gateway) {
        gateway.setEstado(GatewayEstado.CONECTADO);
        gateway.setUltimaConexion(OffsetDateTime.now());
        return gatewayRepository.save(gateway);
    }

    private GatewayResponseDto toDto(Gateway gateway) {
        return GatewayResponseDto.builder()
                .id(gateway.getId())
                .galponId(gateway.getGalponId())
                .gatewayCode(gateway.getGatewayCode())
                .nombre(gateway.getNombre())
                .tipo(gateway.getTipo())
                .ipAddress(gateway.getIpAddress())
                .estado(gateway.getEstado())
                .ultimaConexion(gateway.getUltimaConexion())
                .createdAt(gateway.getCreatedAt())
                .build();
    }
}
