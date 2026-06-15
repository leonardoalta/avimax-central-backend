package com.avimax.central.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExtractorProgrammingDto {
    @NotNull
    private Double temperatureOn;
    @NotNull
    private Double temperatureOff;
    private Boolean active = true;
}
