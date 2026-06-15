package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "extractors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Extractor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private String name;
    private String codeName;
    private String estado;
    private OffsetDateTime createdAt;
}
