package com.epam.rd.autocode.assessment.appliances.dto.response;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class OrderResponse {
    @NotNull
    private Long id;

    @NotNull
    private Long employeeId;

    @NotNull
    private Long clientId;

    @NotNull
    private Set<Long> rowIds = new HashSet<>();

    @NotNull
    private Boolean approved;
}
