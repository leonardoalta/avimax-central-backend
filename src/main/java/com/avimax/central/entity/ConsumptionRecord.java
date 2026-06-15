package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "consumption_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsumptionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private Long flockId;

    private LocalDate consumptionDate;
    private Double waterLiters;
    private Double foodKg;
    private String origin;
    private String syncStatus;
    private OffsetDateTime createdAt;
}
