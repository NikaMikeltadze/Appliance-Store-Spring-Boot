package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper mapper;

    @Override
    @LogQuery("Get All EmployeeResponse")
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @LogQuery("Get EmployeeResponse By ID")
    public EmployeeResponse getById(Long id) {
        return mapper.toResponse(employeeRepository.findById(id).orElseThrow(() ->
                new EmployeeNotFoundException(id, "find")));
    }

    @Override
    @LogQuery("Save EmployeeRequest")
    public void save(EmployeeRequest employee) {
        employeeRepository.save(mapper.toEntity(employee));
    }

    @Override
    @LogQuery("Delete EmployeeResponse By ID")
    public void delete(Long id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
        } else {
            throw new EmployeeNotFoundException(id, "delete");
        }
    }

}
