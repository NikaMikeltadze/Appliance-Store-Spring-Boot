package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderRowNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderRowServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRowServiceImplTest {

    private static final long ORDER_ID = 1L;
    private static final long ORDER_ROW_ID = 10L;
    private static final long ORDER_ROW_ID_2 = 11L;
    private static final BigDecimal AMOUNT = BigDecimal.ONE;
    private static final long NUMBER = 2L;

    @Mock
    private OrderRowRepository orderRowRepository;

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private OrderRowMapper mapper;

    @InjectMocks
    private OrderRowServiceImpl orderRowService;

    @Test
    void getById() {
        final OrderRow row = new OrderRow(ORDER_ROW_ID, null, NUMBER, AMOUNT);
        final Orders orders = new Orders(ORDER_ID, null, null, new HashSet<>(Set.of(row)), false);
        final OrderRowResponse response = new OrderRowResponse();

        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.of(orders));
        when(mapper.toResponse(row, ORDER_ID)).thenReturn(response);

        final Page<OrderRowResponse> actual = orderRowService.getByOrderId(ORDER_ID, 0, 5);

        assertEquals(1, actual.getTotalElements());
        assertEquals(response, actual.getContent().get(0));
        verify(ordersRepository).findById(ORDER_ID);
        verify(mapper).toResponse(row, ORDER_ID);
    }

    @Test
    void getByOrderIdReturnsEmptyWhenPageOutOfBounds() {
        final Orders orders = new Orders(ORDER_ID, null, null, new HashSet<>(), false);

        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.of(orders));

        final Page<OrderRowResponse> actual = orderRowService.getByOrderId(ORDER_ID, 1, 1);

        assertEquals(Page.empty(PageRequest.of(1, 1)).getTotalElements(), actual.getTotalElements());
        verify(ordersRepository).findById(ORDER_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void getByOrderIdThrowsWhenOrderNotExists() {
        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderRowService.getByOrderId(ORDER_ID, 0, 1));
        verify(ordersRepository).findById(ORDER_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteOrderRow() {
        final OrderRow toRemove = new OrderRow(ORDER_ROW_ID, null, NUMBER, AMOUNT);
        final OrderRow another = new OrderRow(ORDER_ROW_ID_2, null, NUMBER, AMOUNT);
        final Orders order = new Orders(ORDER_ID, null, null, new HashSet<>(Set.of(toRemove, another)), false);

        when(orderRowRepository.existsById(ORDER_ROW_ID)).thenReturn(true);
        when(ordersRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        orderRowService.delete(ORDER_ID, ORDER_ROW_ID);

        assertEquals(1, order.getOrderRowSet().size());
        verify(orderRowRepository).existsById(ORDER_ROW_ID);
        verify(ordersRepository).findById(ORDER_ID);
        verify(ordersRepository).save(order);
    }

    @Test
    void deleteThrowsWhenNotExists() {
        when(orderRowRepository.existsById(ORDER_ROW_ID)).thenReturn(false);

        assertThrows(OrderRowNotFoundException.class, () -> orderRowService.delete(ORDER_ID, ORDER_ROW_ID));
        verify(orderRowRepository).existsById(ORDER_ROW_ID);
        verifyNoMoreInteractions(orderRowRepository);
        verifyNoInteractions(ordersRepository, mapper);
    }
}
