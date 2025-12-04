package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrdersRepository ordersRepository;
    private final OrderMapper mapper;
    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final ApplianceRepository applianceRepository;

    @Override
    @LogQuery("Get All OrderResponse")
    public List<OrderResponse> getAll() {
        return ordersRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @LogQuery("Get OrderResponse By ID")
    public OrderResponse getById(Long id) {
        return mapper.toResponse(ordersRepository.findById(id).orElseThrow(() ->
                new OrderNotFoundException(id, "find")));
    }

    @Override
    @LogQuery("Save OrderRequest")
    public void save(OrderRequest order) {
        ordersRepository.save(mapper.toEntity(order));
    }

    @Override
    @LogQuery("Delete Order By ID")
    public void delete(Long id) {
        if (ordersRepository.existsById(id)) {
            ordersRepository.deleteById(id);
        } else {
            throw new OrderNotFoundException(id, "delete");
        }
    }

    @Override
    @Transactional
    @LogQuery("Approve OrderResponse By ID")
    public void approve(Long id) {
        if (ordersRepository.existsById(id)) {
            ordersRepository.approveOrder(id);
        } else {
            throw new OrderNotFoundException(id, "approve");
        }
    }

    @Override
    @Transactional
    @LogQuery("UnApprove OrderResponse By ID")
    public void unApprove(Long id) {
        if (ordersRepository.existsById(id)) {
            ordersRepository.unApproveOrder(id);
        } else {
            throw new OrderNotFoundException(id, "unapprove");
        }

    }

    @Override
    @Transactional
    @LogQuery("Add OrderRow into Order")
    public void addOrderRow(Long id, Long applianceId, Long quantity, BigDecimal price) {
        OrderRow orderRow = new OrderRow();
        Orders order = ordersRepository.findById(id).orElseThrow(() ->
                new OrderNotFoundException(id, "add OrderRow into"));
        orderRow.setOrder(order);
        orderRow.setAppliance(applianceRepository.findById(applianceId).orElseThrow(() ->
                new ApplianceNotFoundException(id, "find")));
        orderRow.setNumber(quantity);
        orderRow.setAmount(price);
        order.getOrderRowSet().add(orderRow);
        applianceInOrderRepository.save(orderRow);
    }

}
