package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {
    @Modifying
    @Query("UPDATE Orders e SET e.approved = true WHERE e.id = :orderId")
    void approveOrder(@Param("orderId") Long orderId);

    @Modifying
    @Query("UPDATE Orders e SET e.approved = false WHERE e.id = :orderId")
    void unApproveOrder(@Param("orderId") Long id);

    boolean existsByClient_Id(Long id);

    Page<Orders> getByClient_Email(String email, Pageable pageable);

    Page<Orders> getByEmployee_Email(String employeeEmail, Pageable pageable);
}
