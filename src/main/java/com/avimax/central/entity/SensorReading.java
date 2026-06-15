package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "sensor_readings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "galpon_id")
    private Long galponId;

    @Column(name = "flock_id")
    private Long flockId;

    @Column(name = "gateway_id")
    private Long gatewayId;

    @Column(name = "sensor_id")
    private Long sensorId;

    @Column(name = "recorded_at")
    private OffsetDateTime recordedAt;

    @Column(name = "source_topic")
    private String sourceTopic;

    @Column(name = "temperature_c")
    private Double temperatureC;

    @Column(name = "humidity_percent")
    private Double humidityPercent;

    @Column(name = "nh3_ppm")
    private Double nh3Ppm;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}