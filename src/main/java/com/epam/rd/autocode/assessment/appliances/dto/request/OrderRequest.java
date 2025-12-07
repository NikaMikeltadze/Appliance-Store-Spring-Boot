package com.epam.rd.autocode.assessment.appliances.dto.request;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotNull
    Long clientID;

    @Nullable
    Long employeeID;

    private Set<OrderRowRequest> orderRows = new HashSet<>();

    boolean approved = false;
}
