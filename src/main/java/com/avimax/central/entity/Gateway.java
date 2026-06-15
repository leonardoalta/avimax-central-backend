package com.avimax.central.entity;

import com.avimax.central.enums.GatewayEstado;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "gateways")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Gateway {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private String gatewayCode;
    private String nombre;
    private String tipo;
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    private GatewayEstado estado;

    private OffsetDateTime ultimaConexion;
    private OffsetDateTime createdAt;
}
