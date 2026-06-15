package com.avimax.central.entity;

import com.avimax.central.enums.FlockStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "flocks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private String name;
    private Integer totalBirds;
    private Integer maleCount;
    private Integer femaleCount;
    private String birdLot;

    @Enumerated(EnumType.STRING)
    private FlockStatus status;

    private OffsetDateTime flockDate;
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    private String notes;
}
