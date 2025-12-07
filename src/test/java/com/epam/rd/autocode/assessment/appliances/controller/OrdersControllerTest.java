package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRowRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderRowServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdersControllerTest {

    private static final long id = 1L;
    private static final long employeeId = 2L;
    private static final String EMAIL = "mail@test.com";

    @Mock
    private OrderServiceImpl orderService;

    @Mock
    private EmployeeServiceImpl employeeService;

    @Mock
    private ClientServiceImpl clientService;

    @Mock
    private ApplianceService applianceService;

    @Mock
    private OrderRowServiceImpl orderRowService;

    @Mock
    private Model model;

    @Mock
    private Authentication authentication;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private OrdersController controller;

    @Test
    void ordersForClient() {
        Page<OrderResponse> page = new PageImpl<>(List.of(new OrderResponse()), PageRequest.of(0, 10), 1);
        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_CLIENT"))).when(authentication).getAuthorities();
        when(authentication.getName()).thenReturn(EMAIL);
        when(orderService.getByClientEmailPaginated(EMAIL, 0, 10)).thenReturn(page);
        String view = controller.orders(0, 10, model, authentication);

        assertEquals("order/orders", view);
        verify(orderService).getByClientEmailPaginated(EMAIL, 0, 10);
        verify(model).addAttribute("orders", page.getContent());
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void ordersForAdmin() {
        Page<OrderResponse> page = new PageImpl<>(List.of(new OrderResponse()), PageRequest.of(0, 10), 1);
        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_ADMIN"))).when(authentication).getAuthorities();
        when(orderService.getPaginated(0, 10)).thenReturn(page);
        when(employeeService.getAll()).thenReturn(List.of());

        String view = controller.orders(0, 10, model, authentication);

        assertEquals("order/orders", view);
        verify(orderService).getPaginated(0, 10);
        verify(model).addAttribute("orders", page.getContent());
        verify(model).addAttribute("employees", List.of());
    }

    @Test
    void addOrder() {
        when(clientService.getByEmail(EMAIL)).thenReturn(new com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse(id, null, EMAIL, null));
        when(authentication.getName()).thenReturn(EMAIL);

        String view = controller.addOrder(authentication);

        assertEquals("redirect:/orders", view);
        verify(orderService).save(any(OrderRequest.class));
    }

    @Test
    void delete() {
        String view = controller.delete(id);

        assertEquals("redirect:/orders", view);
        verify(orderService).delete(id);
    }

    @Test
    void approve() {
        String view = controller.approve(id);

        assertEquals("redirect:/orders", view);
        verify(orderService).approve(id);
    }

    @Test
    void unapprove() {
        String view = controller.unapprove(id);

        assertEquals("redirect:/orders", view);
        verify(orderService).unApprove(id);
    }

    @Test
    void edit() {
        Page<OrderRowResponse> page = new PageImpl<>(List.of(new OrderRowResponse()), PageRequest.of(0, 10), 1);
        when(orderRowService.getByOrderId(id, 0, 10)).thenReturn(page);
        when(orderService.getById(id)).thenReturn(new OrderResponse());
        String view = controller.edit(id, 0, 10, model);

        assertEquals("order/editOrder", view);
        verify(orderRowService).getByOrderId(id, 0, 10);
        verify(model).addAttribute("order", orderService.getById(id));
        verify(model).addAttribute("rows", page.getContent());
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void removeOrderRow() {
        String view = controller.removeOrderRow(id, employeeId);
        assertEquals("redirect:/orders", view);
        verify(orderRowService).delete(id, employeeId);
    }

    @Test
    void choiceAppliance() {
        when(applianceService.getAll()).thenReturn(List.of());
        String view = controller.choiceAppliance(id, model);

        assertEquals("order/choiceAppliance", view);
        verify(model).addAttribute("ordersId", id);
        verify(model).addAttribute("appliances", List.of());
        verify(model).addAttribute(eq("orderRowRequest"), any(OrderRowRequest.class));
    }

    @Test
    void addIntoOrderWithErrors() {
        OrderRowRequest request = new OrderRowRequest();
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.hasFieldErrors("number")).thenReturn(true);
        when(applianceService.getAll()).thenReturn(List.of());
        String view = controller.addIntoOrder(id, request, bindingResult, model);

        assertEquals("order/choiceAppliance", view);
        verify(model).addAttribute("invalidNumber", true);
        verify(model).addAttribute("ordersId", id);
        verify(model).addAttribute("appliances", List.of());
        verify(model).addAttribute("orderRowRequest", request);
        verifyNoInteractions(orderService);
    }

    @Test
    void addIntoOrderSuccess() {
        OrderRowRequest request = new OrderRowRequest();
        request.setApplianceId(id);
        request.setNumber(1L);
        request.setAmount(java.math.BigDecimal.ONE);
        when(bindingResult.hasErrors()).thenReturn(false);
        String view = controller.addIntoOrder(id, request, bindingResult, model);

        assertEquals("redirect:/orders", view);
        verify(orderService).addOrderRow(id, id, 1L, java.math.BigDecimal.ONE);
    }

    @Test
    void assignEmployee() {
        String view = controller.assignEmployee(id, employeeId);
        assertEquals("redirect:/orders", view);
        verify(orderService).assign(id, employeeId);
    }
}
