package com.epam.rd.autocode.assessment.appliances.dto.response;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplianceResponse {
    @NotNull
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String category;

    @NotBlank
    private String model;

    @NotNull
    private ManufacturerDTO manufacturer;

    @NotBlank
    private String powerType;

    @NotBlank
    private String characteristic;

    @NotBlank
    private String description;

    @NotNull
    private Integer power;

    @DecimalMin(value = "0.0")
    private BigDecimal price;
}
