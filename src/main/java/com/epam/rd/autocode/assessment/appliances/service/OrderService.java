package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    List<OrderResponse> getAll();

    OrderResponse getById(Long id);

    void save(OrderRequest order);

    void delete(Long id);

    void approve(Long id);

    void unApprove(Long id);

    void addOrderRow(Long id, Long applianceId, Long quantity, BigDecimal price);
}
