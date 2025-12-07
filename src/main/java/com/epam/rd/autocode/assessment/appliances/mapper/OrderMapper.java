package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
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
    private final OrderRowRepository orderRowRepository;

    public OrderMapper(EmployeeRepository employeeRepository, ClientRepository clientRepository, EmployeeMapper employeeMapper, ClientMapper clientMapper, @Lazy OrderRowMapper orderRowMapper, OrderRowRepository orderRowRepository) {
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.employeeMapper = employeeMapper;
        this.clientMapper = clientMapper;
        this.orderRowMapper = orderRowMapper;
        this.orderRowRepository = orderRowRepository;
    }


    public Orders toEntity(OrderRequest orderRequest) {
        Orders order = new Orders();
        if (orderRequest.getEmployeeID() == null) order.setEmployee(null);
        else
            order.setEmployee(employeeRepository.findById(orderRequest.getEmployeeID()).orElseThrow(() -> new EmployeeNotFoundException(orderRequest.getEmployeeID(), "find")));
        order.setClient(clientRepository.findById(orderRequest.getClientID()).orElseThrow(() -> new ClientNotFoundException(orderRequest.getClientID(), "find")));
        order.setApproved(orderRequest.isApproved());
        return order;
    }

    public OrderResponse toResponse(Orders order) {
        OrderResponse orderResponse = new OrderResponse();

        orderResponse.setId(order.getId());

        if(order.getEmployee() == null) orderResponse.setEmployee(null);
        else orderResponse.setEmployee(employeeMapper.toResponse(order.getEmployee()));
        orderResponse.setClient(clientMapper.toResponse(order.getClient()));

        orderResponse.setOrderRows(
                orderRowRepository
                        .findAllById(
                                order.getOrderRowSet()
                                        .stream()
                                        .map(OrderRow::getId)
                                        .toList()
                        )
                        .stream()
                        .map(orderRow -> orderRowMapper.toResponse(orderRow, order.getId()))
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
