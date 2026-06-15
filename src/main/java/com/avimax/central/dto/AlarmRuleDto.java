package com.avimax.central.dto;

import com.avimax.central.enums.AlarmSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlarmRuleDto {
    private Long galponId;
    @NotBlank private String name;
    @NotBlank private String variable;
    @NotBlank private String conditionType;
    @NotNull private Double threshold;
    private String unit;
    private Integer minimumDurationSeconds;
    @NotNull private AlarmSeverity severity;
    @NotBlank private String message;
    private Boolean active = true;
}
