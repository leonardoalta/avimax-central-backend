package com.avimax.central.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ConsumptionRecordDto {
    private Long flockId;

    @NotNull
    private LocalDate consumptionDate;

    private Double waterLiters;
    private Double foodKg;
}
