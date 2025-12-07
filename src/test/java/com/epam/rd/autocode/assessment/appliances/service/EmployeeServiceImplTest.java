package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.exception.CanNotDeleteEmployeeException;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    private static final long ID = 1L;
    private static final long ID_2 = 2L;
    private static final String NAME = "Test";
    private static final String ANOTHER_NAME = "Test2";
    private static final String EMAIL = "test@gmail.com";
    private static final String ANOTHER_EMAIL = "test2@gmail.com";
    private static final String PASSWORD = "password";
    private static final String DEPARTMENT = "IT";
    private static final String ANOTHER_DEPARTMENT = "Logistics";

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper mapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    @DisplayName("get all employees")
    void getAllReturnsMappedResponses() {
        final Employee firstEmployee = new Employee(ID, NAME, EMAIL, PASSWORD, DEPARTMENT);
        final Employee secondEmployee = new Employee(ID_2, ANOTHER_NAME, ANOTHER_EMAIL, PASSWORD, ANOTHER_DEPARTMENT);

        final EmployeeResponse firstResponse = new EmployeeResponse(ID, NAME, EMAIL, DEPARTMENT);
        final EmployeeResponse secondResponse = new EmployeeResponse(ID_2, ANOTHER_NAME, ANOTHER_EMAIL, ANOTHER_DEPARTMENT);

        when(employeeRepository.findAll()).thenReturn(List.of(firstEmployee, secondEmployee));
        when(mapper.toResponse(firstEmployee)).thenReturn(firstResponse);
        when(mapper.toResponse(secondEmployee)).thenReturn(secondResponse);

        final List<EmployeeResponse> testValue = employeeService.getAll();

        assertEquals(List.of(firstResponse, secondResponse), testValue);
        verify(employeeRepository).findAll();
        verify(mapper).toResponse(firstEmployee);
        verify(mapper).toResponse(secondEmployee);
    }

    @Test
    void getPaginated() {
        final Employee employee = new Employee(ID, NAME, EMAIL, PASSWORD, DEPARTMENT);
        final EmployeeResponse response = new EmployeeResponse(ID, NAME, EMAIL, DEPARTMENT);
        final Page<Employee> page = new PageImpl<>(List.of(employee));
        final PageRequest request = PageRequest.of(1, 5);

        when(employeeRepository.findAll(request)).thenReturn(page);
        when(mapper.toResponse(employee)).thenReturn(response);

        final Page<EmployeeResponse> actual = employeeService.getPaginated(request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), actual.getContent());
        verify(employeeRepository).findAll(request);
        verify(mapper).toResponse(employee);
    }

    @Test
    void getById() {
        final Employee employee = new Employee(ID, NAME, EMAIL, PASSWORD, DEPARTMENT);
        final EmployeeResponse response = new EmployeeResponse(ID, NAME, EMAIL, DEPARTMENT);

        when(employeeRepository.findById(ID)).thenReturn(Optional.of(employee));
        when(mapper.toResponse(employee)).thenReturn(response);

        final EmployeeResponse testResult = employeeService.getById(ID);

        assertEquals(response, testResult);
        verify(employeeRepository).findById(ID);
        verify(mapper).toResponse(employee);
    }

    @Test
    void getByIdThrowsWhenNotExists() {
        when(employeeRepository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getById(ID));
        verify(employeeRepository).findById(ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveEmployee() {
        final EmployeeRequest request = new EmployeeRequest(NAME, EMAIL, PASSWORD, DEPARTMENT);
        final Employee entity = new Employee(ID, NAME, EMAIL, PASSWORD, DEPARTMENT);

        when(mapper.toEntity(request)).thenReturn(entity);
        employeeService.save(request);

        verify(mapper).toEntity(request);
        verify(employeeRepository).save(entity);
    }

    @Test
    void deleteEmployeeWhenExists() {
        when(employeeRepository.existsById(ID)).thenReturn(true);
        employeeService.delete(ID);

        verify(employeeRepository).existsById(ID);
        verify(employeeRepository).deleteById(ID);
    }

    @Test
    void deleteThrowsWhenHasOrders() {
        when(employeeRepository.existsById(ID)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("")).when(employeeRepository).deleteById(ID);

        assertThrows(CanNotDeleteEmployeeException.class, () -> employeeService.delete(ID));
        verify(employeeRepository).existsById(ID);
        verify(employeeRepository).deleteById(ID);
    }

    @Test
    void deleteThrowsWhenNotExist() {
        when(employeeRepository.existsById(ID)).thenReturn(false);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.delete(ID));
        verify(employeeRepository).existsById(ID);
        verify(employeeRepository, never()).deleteById(anyLong());
    }
}
