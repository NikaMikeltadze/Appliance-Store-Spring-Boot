package com.epam.rd.autocode.assessment.appliances.dto.response;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplianceResponse {
    private Long id;

    private String name;

    private String category;

    private String model;

    private ManufacturerDTO manufacturer;

    private String powerType;

    private String characteristic;

    private String description;

    private Integer power;

    private BigDecimal price;
}
