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
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CLIENT"))) {
            String username = authentication.getName();
            orders = orderService.getByClientEmail(username, page, size);
        } else {
            orders = orderService.getPaginated(page, size);
        }
        model.addAttribute("orders", orders);
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", orders.getTotalPages());
        model.addAttribute("size", size);
        return "order/orders";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("order", new OrderRequest());
        model.addAttribute("employees", employeeService.getAll()); //TODO: access denied both on client and employee
        model.addAttribute("clients", clientService.getAll());
        return "order/newOrder";
    }

    @PostMapping("add-order")
    public String addOrder(
            @Valid @ModelAttribute OrderRequest orderRequest,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("order", orderRequest);
            return "order/newOrder";
        }
        orderService.save(orderRequest);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/delete")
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

    @GetMapping("/{id}/edit")
    public String edit(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<OrderRowResponse> rows = orderRowService.getByOrderId(id, page, size);
        model.addAttribute("order", orderService.getById(id));
        model.addAttribute("rows", rows);
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", rows.getTotalPages());
        model.addAttribute("size", size);
        return "order/editOrder";
    }


    @GetMapping("/{id}/delete/{orderRowId}")
    public String removeOrderRow(@PathVariable Long id, @PathVariable Long orderRowId) {
        orderRowService.delete(orderRowId);
        return "redirect:/orders/" + id + "/edit";
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.getAll());
        model.addAttribute("orderRowRequest", new OrderRequest());
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@PathVariable("id") Long id,
                               @Valid @ModelAttribute OrderRowRequest orderRowRequest,
                               BindingResult bindingResult,
                               Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("ordersId", id);
            model.addAttribute("appliances", applianceService.getAll());
            model.addAttribute("orderRowRequest", orderRowRequest);
            return "order/choiceAppliance";
        }

        orderService.addOrderRow(id, orderRowRequest.getApplianceId(), orderRowRequest.getNumber(), orderRowRequest.getAmount());
        return "redirect:/orders/" + id + "/edit";
    }

}
