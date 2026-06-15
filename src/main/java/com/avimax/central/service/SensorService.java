package com.avimax.central.service;

import com.avimax.central.dto.SensorRequestDto;
import com.avimax.central.dto.SensorResponseDto;
import com.avimax.central.entity.Gateway;
import com.avimax.central.entity.Sensor;
import com.avimax.central.enums.SensorEstado;
import com.avimax.central.repository.GatewayRepository;
import com.avimax.central.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SensorService {
    private final SensorRepository sensorRepository;
    private final GatewayRepository gatewayRepository;
    private final GalponService galponService;

    public SensorService(SensorRepository sensorRepository, GatewayRepository gatewayRepository, GalponService galponService) {
        this.sensorRepository = sensorRepository;
        this.gatewayRepository = gatewayRepository;
        this.galponService = galponService;
    }

    public List<SensorResponseDto> findAll() {
        return sensorRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public SensorResponseDto create(SensorRequestDto dto) {
        Gateway gateway = gatewayRepository.findById(dto.getGatewayId())
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
        Sensor sensor = Sensor.builder()
                .gatewayId(gateway.getId())
                .codigo(dto.getCodigo())
                .nombre(dto.getNombre())
                .tipo(dto.getTipo())
                .ubicacion(dto.getUbicacion())
                .unidad(dto.getUnidad())
                .rangoMin(dto.getRangoMin())
                .rangoMax(dto.getRangoMax())
                .calibracionOffset(dto.getCalibracionOffset())
                .estado(dto.getEstado() == null ? SensorEstado.ACTIVO : dto.getEstado())
                .createdAt(OffsetDateTime.now())
                .build();
        return toDto(sensorRepository.save(sensor));
    }

    public SensorResponseDto update(Long id, SensorRequestDto dto) {
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found"));
        Gateway gateway = gatewayRepository.findById(dto.getGatewayId())
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
        sensor.setGatewayId(gateway.getId());
        sensor.setCodigo(dto.getCodigo());
        sensor.setNombre(dto.getNombre());
        sensor.setTipo(dto.getTipo());
        sensor.setUbicacion(dto.getUbicacion());
        sensor.setUnidad(dto.getUnidad());
        sensor.setRangoMin(dto.getRangoMin());
        sensor.setRangoMax(dto.getRangoMax());
        sensor.setCalibracionOffset(dto.getCalibracionOffset());
        sensor.setEstado(dto.getEstado() == null ? sensor.getEstado() : dto.getEstado());
        return toDto(sensorRepository.save(sensor));
    }

    public SensorResponseDto get(Long id) {
        return sensorRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found"));
    }

    public List<SensorResponseDto> findByGateway(Long gatewayId) {
        gatewayRepository.findById(gatewayId).orElseThrow(() -> new IllegalArgumentException("Gateway not found"));
        return sensorRepository.findByGatewayId(gatewayId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<SensorResponseDto> findByGalpon(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        List<Long> gatewayIds = gatewayRepository.findByGalponId(galponId).stream().map(Gateway::getId).toList();
        return sensorRepository.findByGatewayIdIn(gatewayIds).stream().map(this::toDto).collect(Collectors.toList());
    }

    public void touchLastReadingByGatewayAndSensorCode(Long gatewayId, String code) {
        sensorRepository.findByGatewayIdAndCodigo(gatewayId, code).ifPresent(sensor -> {
            sensor.setUltimaLectura(OffsetDateTime.now());
            sensor.setEstado(SensorEstado.ACTIVO);
            sensorRepository.save(sensor);
        });
    }

    private SensorResponseDto toDto(Sensor sensor) {
        return SensorResponseDto.builder()
                .id(sensor.getId())
                .gatewayId(sensor.getGatewayId())
                .codigo(sensor.getCodigo())
                .nombre(sensor.getNombre())
                .tipo(sensor.getTipo())
                .ubicacion(sensor.getUbicacion())
                .unidad(sensor.getUnidad())
                .rangoMin(sensor.getRangoMin())
                .rangoMax(sensor.getRangoMax())
                .calibracionOffset(sensor.getCalibracionOffset())
                .estado(sensor.getEstado())
                .ultimaLectura(sensor.getUltimaLectura())
                .createdAt(sensor.getCreatedAt())
                .build();
    }
}
