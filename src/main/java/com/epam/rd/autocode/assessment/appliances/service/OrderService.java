package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    List<OrderResponse> getAll();

    Page<OrderResponse> getPaginated(int page, int size);

    OrderResponse getById(Long id);

    void save(OrderRequest order);

    void delete(Long id);

    void approve(Long id);

    void unApprove(Long id);

    void addOrderRow(Long id, Long applianceId, Long quantity, BigDecimal price);

    Page<OrderResponse> getByClientEmailPaginated(String username, int page, int size);

    void assign(Long id, Long employeeId);

    Page<OrderResponse> getByEmployeeEmailPaginated(String email, int page, int size);
}
