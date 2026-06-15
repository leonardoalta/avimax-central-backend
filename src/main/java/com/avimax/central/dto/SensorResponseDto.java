package com.avimax.central.dto;

import com.avimax.central.enums.SensorEstado;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
public class SensorResponseDto {
    private Long id;
    private Long gatewayId;
    private String codigo;
    private String nombre;
    private String tipo;
    private String ubicacion;
    private String unidad;
    private Double rangoMin;
    private Double rangoMax;
    private Double calibracionOffset;
    private SensorEstado estado;
    private OffsetDateTime ultimaLectura;
    private OffsetDateTime createdAt;
}
