package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import com.avimax.central.enums.SensorEstado;

@Entity
@Table(name = "sensores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    @Enumerated(EnumType.STRING)
    private SensorEstado estado;
    private OffsetDateTime ultimaLectura;
    private OffsetDateTime createdAt;
}
