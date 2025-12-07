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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController extends BaseController {
    private final OrderServiceImpl orderService;
    private final EmployeeServiceImpl employeeService;
    private final ClientServiceImpl clientService;
    private final ApplianceService applianceService;
    private final OrderRowServiceImpl orderRowService;

    @GetMapping("")
    public String orders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            Authentication authentication) {
        Page<OrderResponse> orders;
        boolean isClient = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CLIENT"));
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (isClient) {
            String email = authentication.getName();
            orders = orderService.getByClientEmailPaginated(email, page, size);
        } else if (!isAdmin) { //EMPLOYEE
            String email = authentication.getName();
            orders = orderService.getByEmployeeEmailPaginated(email, page, size);
        } else {
            orders = orderService.getPaginated(page, size);
        }
        model.addAttribute("orders", orders.getContent());
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", orders.getTotalPages());
        model.addAttribute("size", size);
        if (isAdmin) {
            model.addAttribute("employees", employeeService.getAll());
        }
        return "order/orders";
    }


    @PostMapping("add-order")
    public String addOrder(Authentication auth) {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setClientID(clientService.getByEmail(auth.getName()).getId());
        orderRequest.setEmployeeID(null);
        orderService.save(orderRequest);
        return "redirect:/orders";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        orderService.delete(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/approved")
    public String approve(@PathVariable Long id) {
        orderService.approve(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/unapproved")
    public String unapprove(@PathVariable Long id) {
        orderService.unApprove(id);
        return "redirect:/orders";
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable(name = "id") Long orderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<OrderRowResponse> rows = orderRowService.getByOrderId(orderId, page, size);
        model.addAttribute("order", orderService.getById(orderId));
        model.addAttribute("rows", rows.getContent());
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", rows.getTotalPages());
        model.addAttribute("size", size);
        return "order/editOrder";
    }


    @PostMapping("/{id}/delete/{orderRowId}")
    public String removeOrderRow(@PathVariable Long id, @PathVariable Long orderRowId) {
        orderRowService.delete(id, orderRowId);
        return "redirect:/orders";
    }

    @PostMapping("/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.getAll());
        model.addAttribute("orderRowRequest", new OrderRowRequest());
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@PathVariable("id") Long id,
                               @Valid @ModelAttribute OrderRowRequest orderRowRequest,
                               BindingResult bindingResult,
                               Model model) {

        if (bindingResult.hasErrors()) {
            if (bindingResult.hasFieldErrors("number")) {
                model.addAttribute("invalidNumber", true);
                model.addAttribute("failedApplianceId", orderRowRequest.getApplianceId());
            }
            model.addAttribute("ordersId", id);
            model.addAttribute("appliances", applianceService.getAll());
            model.addAttribute("orderRowRequest", orderRowRequest);
            return "order/choiceAppliance";
        }

        orderService.addOrderRow(id, orderRowRequest.getApplianceId(), orderRowRequest.getNumber(), orderRowRequest.getAmount());
        return "redirect:/orders";
    }

    @PostMapping("/{id}/assign-employee")
    @PreAuthorize("hasRole('ADMIN')")
    public String assignEmployee(@PathVariable Long id, @RequestParam Long employeeId) {
        orderService.assign(id, employeeId);
        return "redirect:/orders";
    }
}
