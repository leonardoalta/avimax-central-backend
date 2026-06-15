package com.avimax.central.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BombaProgrammingDto {
    @NotNull
    private Double temperatureOn;
    @NotNull
    private Double temperatureOff;
    @Min(1)
    private Integer workDurationSeconds;
    private Boolean active = true;
}
