package com.avimax.central.entity;

import com.avimax.central.enums.AlarmStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "alarm_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlarmEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long alarmId;
    private String eventType;
    private String previousStatus;
    private String newStatus;
    private String description;
    private OffsetDateTime eventAt;
}
