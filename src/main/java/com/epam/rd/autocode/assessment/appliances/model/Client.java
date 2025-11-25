package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.*;

@Entity

@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)

@Table(name = "client")
public class Client extends User {
    @Column(nullable = false)
    private String card;
}
