package com.epam.rd.autocode.assessment.appliances.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderRowRequest {
    @NotNull
    private Long applianceId;

    @NotNull
    @Min(1)
    private Long number;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;
}
