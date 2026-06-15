package com.avimax.central.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class WeightRecordDto {
    private Long flockId;

    @NotNull
    @Min(1)
    private Integer sampledBirdsCount;

    @NotNull
    private Double averageWeight;

    /** Edad de la parvada en días al momento del pesaje. Si no se envía se calcula desde startedAt. */
    @Min(0)
    private Integer age;

    private LocalDate recordDate;
    private String gender;
    private String location;
}
