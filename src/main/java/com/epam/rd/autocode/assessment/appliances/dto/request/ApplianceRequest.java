package com.epam.rd.autocode.assessment.appliances.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceRequest {

    @NotBlank(message = "Name is mandatory")
    String name;

    @NotBlank(message = "Category is mandatory")
    String category;

    @NotBlank(message = "Model is mandatory")
    String model;

    @NotNull(message = "Manufacturer is mandatory")
    Long manufacturerId;

    @NotBlank(message = "Power Type is mandatory")
    String powerType;

    @NotBlank(message = "Characteristic is mandatory")
    String characteristic;

    @NotBlank(message = "Description is mandatory")
    String description;

    @NotNull(message = "Power is mandatory")
    Integer power;

    @NotNull(message = "Price is mandatory")
    BigDecimal price;

}
