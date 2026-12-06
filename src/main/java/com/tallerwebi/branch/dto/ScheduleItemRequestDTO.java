package com.tallerwebi.branch.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleItemRequestDTO {

    @NotNull(message = "dayOfWeek is required")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "openTime is required")
    @JsonFormat(pattern = "HH:mm[:ss]")
    private LocalTime openTime;

    @NotNull(message = "closeTime is required")
    @JsonFormat(pattern = "HH:mm[:ss]")
    private LocalTime closeTime;
}
