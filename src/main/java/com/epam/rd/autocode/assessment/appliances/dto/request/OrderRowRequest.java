package com.epam.rd.autocode.assessment.appliances.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderRowRequest {
    @NotNull
    private Long applianceId;

    @DecimalMin("0.0")
    private Long number;

    @DecimalMin("0.0")
    private BigDecimal amount;
}
