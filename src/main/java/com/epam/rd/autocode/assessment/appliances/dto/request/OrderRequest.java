package com.epam.rd.autocode.assessment.appliances.dto.request;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotNull
    Long clientID;

    @NotNull
    Long employeeID;

    boolean approved = false;
}
