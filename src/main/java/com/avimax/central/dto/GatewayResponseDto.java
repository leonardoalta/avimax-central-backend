package com.avimax.central.dto;

import com.avimax.central.enums.GatewayEstado;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
public class GatewayResponseDto {
    private Long id;
    private Long galponId;
    private String gatewayCode;
    private String nombre;
    private String tipo;
    private String ipAddress;
    private GatewayEstado estado;
    private OffsetDateTime ultimaConexion;
    private OffsetDateTime createdAt;
}
