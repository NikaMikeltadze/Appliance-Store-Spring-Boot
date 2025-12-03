package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final EmployeeMapper employeeMapper;
    private final ClientMapper clientMapper;
    private final OrderRowMapper orderRowMapper;

    public OrderMapper(EmployeeRepository employeeRepository, ClientRepository clientRepository, EmployeeMapper employeeMapper, ClientMapper clientMapper, @Lazy OrderRowMapper orderRowMapper) {
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.employeeMapper = employeeMapper;
        this.clientMapper = clientMapper;
        this.orderRowMapper = orderRowMapper;
    }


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
        OrderResponse orderResponse = new OrderResponse();

        orderResponse.setId(order.getId());

        orderResponse.setEmployee(employeeMapper.toResponse(order.getEmployee()));
        orderResponse.setClient(clientMapper.toResponse(order.getClient()));

        orderResponse.setOrderRows(
                order.getOrderRowSet()
                        .stream()
                        .map(orderRowMapper::toResponse)
                        .collect(Collectors.toSet())
        );

        orderResponse.setAmount(
                orderResponse.getOrderRows()
                        .stream()
                        .map(orderRow -> orderRow.getAmount().multiply(BigDecimal.valueOf(orderRow.getNumber())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        orderResponse.setApproved(order.getApproved());
        return orderResponse;
    }
}
