package com.epam.rd.autocode.assessment.appliances.dto.common;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ManufacturerDTO {
    @Nullable
    Long id;

    @NotNull
    @NotBlank
    String name;
}