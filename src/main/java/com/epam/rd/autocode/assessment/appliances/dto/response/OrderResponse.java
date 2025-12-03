package com.epam.rd.autocode.assessment.appliances.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;

    private EmployeeResponse employee;

    private ClientResponse client;

    private Set<OrderRowResponse> orderRows = new HashSet<>();

    private boolean approved;

    private BigDecimal amount;
}
