package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderSecurityTest {

    private static final long ORDER_ID = 1L;
    private static final String EMAIL = "client1@gmail.com";
    private static final String OTHER_EMAIL = "client2@gmail.com";

    @Mock
    private OrdersRepository ordersRepository;

    @InjectMocks
    private OrderSecurity orderSecurity;

    private Orders orderWithEmail(String email) {
        Client client = new Client();
        client.setEmail(email);
        Orders orders = new Orders();
        orders.setClient(client);
        return orders;
    }

    @Test
    void isOwnerOfOrderTrue() {
        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithEmail(EMAIL)));

        boolean result = orderSecurity.isOwnerOfOrder(ORDER_ID, EMAIL);

        assertTrue(result);
        verify(ordersRepository).findById(ORDER_ID);
    }

    @Test
    void isOwnerOfOrderFalse() {
        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithEmail(OTHER_EMAIL)));

        boolean result = orderSecurity.isOwnerOfOrder(ORDER_ID, EMAIL);

        assertFalse(result);
        verify(ordersRepository).findById(ORDER_ID);
    }

    @Test
    void isOwnerOfOrderFalseNotExist() {
        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        boolean result = orderSecurity.isOwnerOfOrder(ORDER_ID, EMAIL);

        assertFalse(result);
        verify(ordersRepository).findById(ORDER_ID);
    }
}
