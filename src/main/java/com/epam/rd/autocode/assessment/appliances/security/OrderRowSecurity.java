package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("orderRowSecurity")
@RequiredArgsConstructor
public class OrderRowSecurity {
    private final OrderRowRepository repository;

    public boolean isOwner(Long id, String username) {
        Optional<OrderRow> orderRow = repository.findById(id);
        return orderRow.isPresent() && orderRow.get().getOrder().getClient().getName().equals(username);
    }
}