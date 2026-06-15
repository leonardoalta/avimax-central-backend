package com.avimax.central.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ActuatorProgrammingRequest {

    @NotNull(message = "temperatureOn es obligatorio")
    private Double temperatureOn;

    @NotNull(message = "temperatureOff es obligatorio")
    private Double temperatureOff;

    @Positive(message = "workDurationSeconds debe ser positivo")
    private Integer workDurationSeconds;

    private Boolean dispatchNow;

    public Double getTemperatureOn() { return temperatureOn; }
    public void setTemperatureOn(Double temperatureOn) { this.temperatureOn = temperatureOn; }

    public Double getTemperatureOff() { return temperatureOff; }
    public void setTemperatureOff(Double temperatureOff) { this.temperatureOff = temperatureOff; }

    public Integer getWorkDurationSeconds() { return workDurationSeconds; }
    public void setWorkDurationSeconds(Integer workDurationSeconds) { this.workDurationSeconds = workDurationSeconds; }

    public Boolean getDispatchNow() { return dispatchNow; }
    public void setDispatchNow(Boolean dispatchNow) { this.dispatchNow = dispatchNow; }
}
