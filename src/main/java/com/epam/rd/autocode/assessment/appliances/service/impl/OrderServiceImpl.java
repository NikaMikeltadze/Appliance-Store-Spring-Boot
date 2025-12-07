package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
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
    private final OrderRowRepository orderRowRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    @LogQuery("Get All OrderResponse")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public List<OrderResponse> getAll() {
        return ordersRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @LogQuery("Get All OrderResponse Paginated")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public Page<OrderResponse> getPaginated(int page, int size) {
        return ordersRepository.findAll(PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE') or @orderSecurity.isOwnerOfOrder(#id,authentication.name)")
    @LogQuery("Get OrderResponse By ID")
    public OrderResponse getById(Long id) {
        return mapper.toResponse(ordersRepository.findById(id).orElseThrow(() ->
                new OrderNotFoundException(id, "find")));
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    @LogQuery("Save OrderRequest")
    public void save(OrderRequest order) {
        ordersRepository.save(mapper.toEntity(order));
    }

    @Override
    @LogQuery("Delete Order By ID")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE') or @orderSecurity.isOwnerOfOrder(#id,authentication.name)")
    public void delete(Long id) {
        if (ordersRepository.existsById(id)) {
            Orders order = ordersRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id, "find"));
            order.getOrderRowSet().clear();
            ordersRepository.save(order); // clear child OrderRow s first
            ordersRepository.deleteById(id);
        } else {
            throw new OrderNotFoundException(id, "delete");
        }
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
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
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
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
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE') or @orderSecurity.isOwnerOfOrder(#id,authentication.name)")
    @LogQuery("Add OrderRow into Order")
    public void addOrderRow(Long id, Long applianceId, Long quantity, BigDecimal price) {
        OrderRow orderRow = new OrderRow();
        Orders order = ordersRepository.findById(id).orElseThrow(() ->
                new OrderNotFoundException(id, "add OrderRow into"));
        Appliance appliance = applianceRepository.findById(applianceId).orElseThrow(() ->
                new ApplianceNotFoundException(id, "find"));

        orderRow.setAppliance(appliance);
        orderRow.setNumber(quantity);
        orderRow.setAmount(price);

        order.getOrderRowSet().add(orderRow);

        orderRowRepository.save(orderRow);
    }

    @Override
    public Page<OrderResponse> getByClientEmailPaginated(String email, int page, int size) {
        return ordersRepository.getByClient_Email(email, PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Override
    public void assign(Long id, Long employeeId) {
        Orders order = ordersRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id, "find"));

        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        order.setEmployee(employee);
        ordersRepository.save(order);
    }

    @Override
    public Page<OrderResponse> getByEmployeeEmailPaginated(String email, int page, int size) {
        return ordersRepository.getByEmployee_Email(email, PageRequest.of(page, size)).map(mapper::toResponse);
    }
}
