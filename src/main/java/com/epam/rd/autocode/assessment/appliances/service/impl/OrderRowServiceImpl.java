package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.exception.OrderRowNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.epam.rd.autocode.assessment.appliances.service.OrderRowService;

@Service
@RequiredArgsConstructor
public class OrderRowServiceImpl implements OrderRowService {
    private final OrderRowRepository repository;
    private final OrderRowMapper mapper;

    @Override
    public Page<OrderRowResponse> getByOrderId(Long id, int page, int size) {
        return repository.findAllByOrderId(id, PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Override
    @LogQuery("Delete OrderRow By ID")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE') or @orderRowSecurity.isOwner(orderRowId,authentication.name)")
    public void delete(Long orderRowId) {
        if (repository.existsById(orderRowId)) {
            repository.deleteById(orderRowId);
        } else {
            throw new OrderRowNotFoundException(orderRowId, "delete");
        }

    }
}
