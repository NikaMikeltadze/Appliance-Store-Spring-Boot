package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final long orderId = 1L;
    private static final long employeeId = 3L;
    private static final long applianceId = 4L;
    private static final long NUMBER = 2L;
    private static final BigDecimal PRICE = new BigDecimal("3.14");

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private OrderMapper mapper;

    @Mock
    private ApplianceInOrderRepository applianceInOrderRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    @Mock
    private OrderRowRepository orderRowRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Orders orderWithRows() {
        Orders orders = new Orders();
        orders.setId(orderId);
        orders.setOrderRowSet(new HashSet<>(List.of(new OrderRow(10L, null, 1L, BigDecimal.ONE))));
        orders.setApproved(false);
        return orders;
    }

    @Test
    void getAll() {
        final Orders first = new Orders();
        first.setId(1L);
        final Orders second = new Orders();
        second.setId(2L);
        final OrderResponse firstResponse = new OrderResponse();
        final OrderResponse secondResponse = new OrderResponse();

        when(ordersRepository.findAll()).thenReturn(List.of(first, second));
        when(mapper.toResponse(first)).thenReturn(firstResponse);
        when(mapper.toResponse(second)).thenReturn(secondResponse);

        final List<OrderResponse> actual = orderService.getAll();

        assertEquals(List.of(firstResponse, secondResponse), actual);
        verify(ordersRepository).findAll();
        verify(mapper).toResponse(first);
        verify(mapper).toResponse(second);
    }

    @Test
    void getPaginated() {
        final Orders order = new Orders();
        final OrderResponse response = new OrderResponse();
        final PageRequest request = PageRequest.of(0, 2);
        final Page<Orders> page = new PageImpl<>(List.of(order));

        when(ordersRepository.findAll(request)).thenReturn(page);
        when(mapper.toResponse(order)).thenReturn(response);

        final Page<OrderResponse> actual = orderService.getPaginated(request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), actual.getContent());
        verify(ordersRepository).findAll(request);
        verify(mapper).toResponse(order);
    }

    @Test
    void getById() {
        final Orders orders = new Orders();
        final OrderResponse response = new OrderResponse();

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(orders));
        when(mapper.toResponse(orders)).thenReturn(response);

        final OrderResponse actual = orderService.getById(orderId);

        assertEquals(response, actual);
        verify(ordersRepository).findById(orderId);
        verify(mapper).toResponse(orders);
    }

    @Test
    void getByIdThrowsWhenNotExists() {
        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getById(orderId));
        verify(ordersRepository).findById(orderId);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveOrder() {
        final OrderRequest request = new OrderRequest();
        final Orders entity = new Orders();

        when(mapper.toEntity(request)).thenReturn(entity);

        orderService.save(request);

        verify(mapper).toEntity(request);
        verify(ordersRepository).save(entity);
    }

    @Test
    void deleteOrder() {
        final Orders orders = orderWithRows();

        when(ordersRepository.existsById(orderId)).thenReturn(true);
        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(orders));

        orderService.delete(orderId);

        assertEquals(0, orders.getOrderRowSet().size());
        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository).findById(orderId);
        verify(ordersRepository).save(orders);
        verify(ordersRepository).deleteById(orderId);
    }

    @Test
    void deleteThrowsWhenNotExists() {
        when(ordersRepository.existsById(orderId)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.delete(orderId));
        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository, never()).deleteById(anyLong());
    }

    @Test
    void approveOrder() {
        when(ordersRepository.existsById(orderId)).thenReturn(true);

        orderService.approve(orderId);

        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository).approveOrder(orderId);
    }

    @Test
    void approveThrowsWhenNotExists() {
        when(ordersRepository.existsById(orderId)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.approve(orderId));
        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository, never()).approveOrder(anyLong());
    }

    @Test
    void unApproveOrder() {
        when(ordersRepository.existsById(orderId)).thenReturn(true);

        orderService.unApprove(orderId);

        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository).unApproveOrder(orderId);
    }

    @Test
    void unApproveThrowsWhenNotExists() {
        when(ordersRepository.existsById(orderId)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.unApprove(orderId));
        verify(ordersRepository).existsById(orderId);
        verify(ordersRepository, never()).unApproveOrder(anyLong());
    }

    @Test
    void addOrderRow() {
        final Orders orders = new Orders(orderId, null, null, new HashSet<>(), false);
        final Appliance appliance = new Appliance();
        appliance.setId(applianceId);

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(orders));
        when(applianceRepository.findById(applianceId)).thenReturn(Optional.of(appliance));

        orderService.addOrderRow(orderId, applianceId, NUMBER, PRICE);

        final ArgumentCaptor<OrderRow> captor = ArgumentCaptor.forClass(OrderRow.class);
        verify(orderRowRepository).save(captor.capture());
        final OrderRow saved = captor.getValue();

        assertEquals(appliance, saved.getAppliance());
        assertEquals(NUMBER, saved.getNumber());
        assertEquals(PRICE, saved.getAmount());
        assertEquals(1, orders.getOrderRowSet().size());
    }

    @Test
    void addOrderRowThrowsWhenOrderNotExists() {
        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.addOrderRow(orderId, applianceId, NUMBER, PRICE));
        verify(ordersRepository).findById(orderId);
        verifyNoInteractions(applianceRepository, orderRowRepository);
    }

    @Test
    void addOrderRowThrowsWhenApplianceNotExists() {
        final Orders orders = new Orders(orderId, null, null, new HashSet<>(), false);

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(orders));
        when(applianceRepository.findById(applianceId)).thenReturn(Optional.empty());

        assertThrows(ApplianceNotFoundException.class, () -> orderService.addOrderRow(orderId, applianceId, NUMBER, PRICE));
        verify(ordersRepository).findById(orderId);
        verify(applianceRepository).findById(applianceId);
        verifyNoInteractions(orderRowRepository);
    }

    @Test
    void getByClientEmailPaginated() {
        final Orders order = new Orders();
        final OrderResponse response = new OrderResponse();
        final PageRequest request = PageRequest.of(0, 2);
        final Page<Orders> page = new PageImpl<>(List.of(order));

        when(ordersRepository.getByClient_Email("mail", request)).thenReturn(page);
        when(mapper.toResponse(order)).thenReturn(response);

        final Page<OrderResponse> actual = orderService.getByClientEmailPaginated("mail", request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), actual.getContent());
        verify(ordersRepository).getByClient_Email("mail", request);
        verify(mapper).toResponse(order);
    }

    @Test
    void getByEmployeeEmailPaginated() {
        final Orders order = new Orders();
        final OrderResponse response = new OrderResponse();
        final PageRequest request = PageRequest.of(1, 1);
        final Page<Orders> page = new PageImpl<>(List.of(order));

        when(ordersRepository.getByEmployee_Email("emp", request)).thenReturn(page);
        when(mapper.toResponse(order)).thenReturn(response);

        final Page<OrderResponse> actual = orderService.getByEmployeeEmailPaginated("emp", request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), actual.getContent());
        verify(ordersRepository).getByEmployee_Email("emp", request);
        verify(mapper).toResponse(order);
    }

    @Test
    void assignEmployee() {
        final Orders order = new Orders(orderId, null, null, new HashSet<>(), false);
        final Employee employee = new Employee();
        employee.setId(employeeId);

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        orderService.assign(orderId, employeeId);

        verify(ordersRepository).findById(orderId);
        verify(employeeRepository).findById(employeeId);
        verify(ordersRepository).save(order);
        assertEquals(employee, order.getEmployee());
    }

    @Test
    void assignSetsEmployeeToNullWhenNotExists() {
        final Orders order = new Orders(orderId, null, null, new HashSet<>(), false);

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        orderService.assign(orderId, employeeId);

        assertNull(order.getEmployee());
        verify(ordersRepository).save(order);
    }

    @Test
    void assignThrowsWhenOrderNotExists() {
        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.assign(orderId, employeeId));
        verify(ordersRepository).findById(orderId);
        verifyNoInteractions(employeeRepository);
    }
}
