package com.avimax.central.dto;

import com.avimax.central.enums.GatewayEstado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GatewayRequestDto {
    @NotNull
    private Long galponId;

    @NotBlank
    private String gatewayCode;

    @NotBlank
    private String nombre;

    private String tipo;
    private String ipAddress;
    private GatewayEstado estado = GatewayEstado.SIN_DATOS;
}
