package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {
    private final OrdersRepository ordersRepository;

    public boolean isOwner(Long id, String username) {
        Optional<Orders> order = ordersRepository.findById(id);
        return order.isPresent() && order.get().getClient().getName().equals(username);
    }
}