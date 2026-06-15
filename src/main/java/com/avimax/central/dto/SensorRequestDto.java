package com.avimax.central.dto;

import com.avimax.central.enums.SensorEstado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SensorRequestDto {
    @NotNull
    private Long gatewayId;

    @NotBlank
    private String codigo;

    @NotBlank
    private String nombre;

    private String tipo;
    private String ubicacion;
    private String unidad;
    private Double rangoMin;
    private Double rangoMax;
    private Double calibracionOffset;
    private SensorEstado estado = SensorEstado.ACTIVO;
}
