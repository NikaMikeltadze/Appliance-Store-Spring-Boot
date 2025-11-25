package com.epam.rd.autocode.assessment.appliances.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class OrderRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "appliance_id")
    private Appliance appliance;

    @DecimalMin("0.0")
    private Long number;

    @DecimalMin("0.0")
    private BigDecimal amount;
}
