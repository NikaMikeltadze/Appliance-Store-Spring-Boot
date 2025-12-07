package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController extends BaseController {
    private final EmployeeServiceImpl employeeService;


    @GetMapping
    public String employees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<EmployeeResponse> clients = employeeService.getPaginated(page, size);
        model.addAttribute("employees", clients);
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", clients.getTotalPages());
        model.addAttribute("size", size);

        return "employee/employees";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("employee", new EmployeeRequest());
        return "employee/newEmployee";
    }

    @PostMapping("add-employee")
    public String addEmployee(
            @Valid @ModelAttribute("employee") EmployeeRequest employeeRequest,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employee", employeeRequest);
            return "employee/newEmployee";
        }
        employeeService.save(employeeRequest);
        return "redirect:/employees";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        employeeService.delete(id);
        return "redirect:/employees";
    }
}
