package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(this::entityToResp)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeResponse getById(Long id) {
        return entityToResp(employeeRepository.findById(id).orElse(null));
    }

    @Override
    public void save(EmployeeRequest employee) {
        employeeRepository.save(reqToEntity(employee));
    }

    @Override
    public void delete(Long id) {
        employeeRepository.deleteById(id);
    }

    private EmployeeResponse entityToResp(Employee employee) {
        return modelMapper.map(employee, EmployeeResponse.class);
    }

    private Employee reqToEntity(EmployeeRequest employee) {
        return modelMapper.map(employee, Employee.class);
    }
}
