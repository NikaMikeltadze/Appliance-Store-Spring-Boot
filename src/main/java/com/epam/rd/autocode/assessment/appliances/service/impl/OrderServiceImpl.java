package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrdersRepository ordersRepository;
    private final ModelMapper modelMapper;
    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ApplianceRepository applianceRepository;

    public OrderServiceImpl(OrdersRepository ordersRepository, ModelMapper modelMapper, ApplianceInOrderRepository applianceInOrderRepository, EmployeeRepository employeeRepository, ClientRepository clientRepository, ApplianceRepository applianceRepository) {
        this.ordersRepository = ordersRepository;
        this.modelMapper = modelMapper;
        this.applianceInOrderRepository = applianceInOrderRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.applianceRepository = applianceRepository;
    }

    @Override
    public List<OrderResponse> getAll() {
        return ordersRepository.findAll()
                .stream()
                .map(this::entityToResp)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getById(Long id) {
        return entityToResp(ordersRepository.findById(id).orElse(null));
    }

    @Override
    public void save(OrderRequest order) {
        ordersRepository.save(reqToEntity(order));
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public void approve(Long id) {
        ordersRepository.approveOrder(id);
    }

    private OrderResponse entityToResp(Orders order) {
        OrderResponse resp = modelMapper.map(order, OrderResponse.class);
        resp.setRowIds(
                applianceInOrderRepository.findAllByApplianceId(order.getId())
        );

        return resp;
    }

    private Orders reqToEntity(OrderRequest order) {
        Orders orderEntity = new Orders();
        orderEntity.setApproved(order.isApproved());
        Employee employee = employeeRepository.findById(order.getEmployeeID()).orElse(null);
        Client client = clientRepository.findById(order.getClientID()).orElse(null);
        Set<OrderRow> orderRow = order.getOrderRows()
                .stream()
                .map(rowReq -> {
                    OrderRow orderRow1 = new OrderRow();
                    orderRow1.setAmount(rowReq.getAmount());
                    orderRow1.setNumber(rowReq.getNumber());
                    orderRow1.setAppliance(applianceRepository.findById(rowReq.getApplianceId()).orElse(null));
                    return orderRow1;
                })
                .collect(Collectors.toSet());

        orderEntity.setEmployee(employee);
        orderEntity.setClient(client);
        orderEntity.setOrderRowSet(orderRow);

        return orderEntity;
    }
}
