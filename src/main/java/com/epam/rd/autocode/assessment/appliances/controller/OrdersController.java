package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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

    @GetMapping
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAll());
        return "order/orders";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("order", new OrderRequest());
        model.addAttribute("clientChosen", new ClientResponse());
        model.addAttribute("employee", new EmployeeRequest());
        model.addAttribute("employees", employeeService.getAll());
        model.addAttribute("clients", clientService.getAll());
        return "order/newOrder";
    }


}
