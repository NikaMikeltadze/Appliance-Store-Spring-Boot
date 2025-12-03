package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrdersRepository ordersRepository;
    private final OrderMapper mapper;
    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final ApplianceRepository applianceRepository;

    @Override
    public List<OrderResponse> getAll() {
        return ordersRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getById(Long id) {
        return mapper.toResponse(Objects.requireNonNull(ordersRepository.findById(id).orElse(null)));
    }

    @Override
    public void save(OrderRequest order) {
        ordersRepository.save(mapper.toEntity(order));
    }

    @Override
    public void delete(Long id) {
        ordersRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void approve(Long id) {
        ordersRepository.approveOrder(id);
    }

    @Override
    @Transactional
    public void unApprove(Long id) {
        ordersRepository.unApproveOrder(id);
    }

    @Override
    @Transactional
    public void addOrderRow(Long id, Long applianceId, Long quantity, BigDecimal price) {
        OrderRow orderRow = new OrderRow();
        Orders order = ordersRepository.findById(id).orElseThrow(IllegalArgumentException::new); // TODO:exception
        orderRow.setOrder(order);
        orderRow.setAppliance(applianceRepository.findById(applianceId).orElse(null));
        orderRow.setNumber(quantity);
        orderRow.setAmount(price);

        order.getOrderRowSet().add(orderRow);

        applianceInOrderRepository.save(orderRow);
    }

}
