package com.avimax.central.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
public class DashboardGeneralDto {
    private Integer totalGalpones;
    private Integer galponesNormales;
    private Integer galponesAdvertencia;
    private Integer galponesCriticos;
    private Integer gatewaysOffline;
    private Integer alertasCriticas;
    private OffsetDateTime ultimaActualizacion;
    private List<GalponSummaryDto> galpones;

    @Data
    @Builder
    public static class GalponSummaryDto {
        private Long galponId;
        private String codigo;
        private String nombre;
        private String estado;
        private String gatewayEstado;
        private OffsetDateTime ultimaLectura;
        private FlockDto parvada;
        private ReadingDto lecturaActual;
        private Integer alertasActivas;
        private ActuatorsDto actuadoresActivos;
    }

    @Data
    @Builder
    public static class FlockDto {
        private Long id;
        private String nombre;
        private Integer dia;
        private Integer avesIniciales;
        private Integer avesActuales;
        private Integer mortalidadHoy;
    }

    @Data
    @Builder
    public static class ReadingDto {
        private Double temperatura;
        private Double humedad;
        private Double nh3;
    }

    @Data
    @Builder
    public static class ActuatorsDto {
        private Integer extractoresOn;
        private Integer criadorasOn;
        private Integer bombasOn;
    }
}
