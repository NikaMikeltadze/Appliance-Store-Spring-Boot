package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllErTest {

    private static final long id = 1L;

    @Mock
    private EmployeeServiceImpl employeeService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private EmployeeController controller;

    @Test
    void employeesPaged() {
        Page<EmployeeResponse> page = new PageImpl<>(List.of(new EmployeeResponse()));
        when(employeeService.getPaginated(0, 10)).thenReturn(page);

        String view = controller.employees(0, 10, model);

        assertEquals("employee/employees", view);
        verify(employeeService).getPaginated(0, 10);
        verify(model).addAttribute("employees", page);
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void addEmployee() {
        String view = controller.add(model);

        assertEquals("employee/newEmployee", view);
        verify(model).addAttribute(eq("employee"), any(EmployeeRequest.class));
    }

    @Test
    void addEmployeeWithError() {
        EmployeeRequest request = new EmployeeRequest();
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = controller.addEmployee(request, bindingResult, model);

        assertEquals("employee/newEmployee", view);
        verify(bindingResult).hasErrors();
        verify(model).addAttribute("employee", request);
        verifyNoInteractions(employeeService);
    }

    @Test
    void addEmployeeSuccess() {
        EmployeeRequest request = new EmployeeRequest();
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.addEmployee(request, bindingResult, model);

        assertEquals("redirect:/employees", view);
        verify(employeeService).save(request);
    }

    @Test
    void delete() {
        String view = controller.delete(id);

        assertEquals("redirect:/employees", view);
        verify(employeeService).delete(id);
    }
}
