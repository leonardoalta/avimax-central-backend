package com.avimax.central.entity;

import com.avimax.central.enums.GalponEstado;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "galpones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Galpon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String codigo;

    private String nombre;
    private String ubicacion;
    private String responsable;
    private Integer capacidadAves;

    @Enumerated(EnumType.STRING)
    private GalponEstado estado;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
