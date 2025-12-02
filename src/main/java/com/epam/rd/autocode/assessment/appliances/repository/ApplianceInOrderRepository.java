package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface ApplianceInOrderRepository extends JpaRepository<OrderRow, Long> {

    @NotNull
    Set<OrderRow> findAllByApplianceId(Long applianceId);
}
