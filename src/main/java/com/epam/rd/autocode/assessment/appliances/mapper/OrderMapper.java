package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final ModelMapper modelMapper;
    private final OrdersRepository ordersRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final OrderRowMapper orderRowMapper;


    public Orders toEntity(OrderRequest orderRequest) {
        Orders order = new Orders();
        order.setEmployee(employeeRepository.findById(orderRequest.getEmployeeID()).orElse(null));
        order.setClient(clientRepository.findById(orderRequest.getClientID()).orElse(null));
        order.setApproved(orderRequest.isApproved());
        order.setOrderRowSet(
                orderRequest
                        .getOrderRows()
                        .stream()
                        .map(orderRowMapper::toEntity)
                        .collect(Collectors.toSet())
        );
        return order;
    }

    public OrderResponse toResponse(Orders order) {
        OrderResponse orderResponse = modelMapper.map(order, OrderResponse.class);
        orderResponse.setOrderRows(
                order.getOrderRowSet()
                        .stream()
                        .map(orderRowMapper::toResponse)
                        .collect(Collectors.toSet())
        );

        orderResponse.setAmount(
                orderResponse.getOrderRows()
                        .stream()
                        .map(orderRow -> orderRow.getAmount().multiply(orderRow.getAppliance().getPrice()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        return orderResponse;
    }
}
