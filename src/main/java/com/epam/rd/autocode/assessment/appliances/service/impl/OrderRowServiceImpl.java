package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderRowNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.epam.rd.autocode.assessment.appliances.service.OrderRowService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderRowServiceImpl implements OrderRowService {
    private final OrderRowRepository repository;
    private final OrdersRepository ordersRepository;
    private final OrderRowMapper mapper;

    @Override
    public Page<OrderRowResponse> getByOrderId(Long id, int page, int size) {
        Orders order = ordersRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id, "find"));
        List<OrderRow> orderRowSet = new ArrayList<>(order.getOrderRowSet());

        int start = page * size;
        int end = Math.min(start + size, orderRowSet.size());

        if (start > orderRowSet.size()) {
            return Page.empty();
        }

        List<OrderRowResponse> content = orderRowSet.subList(start, end)
                .stream()
                .map(row -> mapper.toResponse(row, id))
                .toList();

        return new PageImpl<>(content, PageRequest.of(page, size), orderRowSet.size());
    }

    @Override
    @LogQuery("Delete OrderRow By ID")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE') or @orderSecurity.isOwnerOfOrder(#id,authentication.name)")
    public void delete(Long id, Long orderRowId) {
        if (repository.existsById(orderRowId)) {
            Orders order = ordersRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id, "find"));
            order.getOrderRowSet().removeIf(orderRow -> orderRow.getId().equals(orderRowId));
            ordersRepository.save(order);
        } else {
            throw new OrderRowNotFoundException(orderRowId, "delete");
        }

    }
}
