package com.tallerwebi.branch.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateBranchSchedulesRequestDTO {

    @NotNull(message = "schedules list is required")
    @Valid
    private List<ScheduleItemRequestDTO> schedules;
}
