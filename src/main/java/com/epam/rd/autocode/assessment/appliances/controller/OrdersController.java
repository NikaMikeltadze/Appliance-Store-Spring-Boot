package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrdersController {
    private final OrderServiceImpl orderService;
    private final EmployeeServiceImpl employeeService;
    private final ClientServiceImpl clientService;

    public OrdersController(OrderServiceImpl orderService, EmployeeServiceImpl employeeService, ClientServiceImpl clientService) {
        this.orderService = orderService;
        this.employeeService = employeeService;
        this.clientService = clientService;
    }

    @GetMapping("")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAll());
        return "order/orders";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("order", new OrderRequest());
        model.addAttribute("employees", employeeService.getAll());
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

    @Transactional
    @GetMapping("/{id}/approved")
    public String approve(@PathVariable Long id) {
        orderService.approve(id);
        return "redirect:/orders";
    }

    @Transactional
    @GetMapping("/{id}/unapproved")
    public String unapprove(@PathVariable Long id) {
        orderService.unApprove(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getById(id));
        // TODO: implement this and related todos (OrderResponse)
        return "order/editOrder";
    }


}
