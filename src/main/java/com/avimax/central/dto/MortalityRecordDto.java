package com.avimax.central.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MortalityRecordDto {

    @NotNull
    @Min(0)
    private Integer maleCount;

    @NotNull
    @Min(0)
    private Integer femaleCount;

    private String observations;
}
