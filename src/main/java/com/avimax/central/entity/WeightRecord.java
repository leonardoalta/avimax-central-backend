package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "weight_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeightRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private Long flockId;

    private Integer sampledBirdsCount;
    private Double averageWeight;
    private Integer ageDays;
    private LocalDate recordDate;
    private String gender;
    private String location;
    private String origin;
    private String syncStatus;
    private OffsetDateTime createdAt;
}
