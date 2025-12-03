package com.epam.rd.autocode.assessment.appliances.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Orders order;

    @ManyToOne
    @JoinColumn(name = "appliance_id")
    private Appliance appliance;

    @DecimalMin("0.0")
    private Long number;

    @DecimalMin("0.0")
    private BigDecimal amount;
}
