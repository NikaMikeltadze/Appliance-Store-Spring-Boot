package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRowRepository extends JpaRepository<OrderRow, Long> {

    @Query("SELECT o.client.name FROM Orders o JOIN o.orderRowSet r WHERE r.id = :id")
    String findClientNameByOrderRowId(Long id);
}
