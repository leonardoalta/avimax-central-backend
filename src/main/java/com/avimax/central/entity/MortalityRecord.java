package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "mortality_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MortalityRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private Long flockId;

    private LocalDate recordDate;
    private Integer ageDays;
    private Integer maleCount;
    private Integer femaleCount;
    private Integer totalCount;
    private String observations;
    private String origin;

    private String syncStatus;
    private OffsetDateTime createdAt;
}
