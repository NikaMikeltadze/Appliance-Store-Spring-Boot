package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {
    private final ModelMapper modelMapper;

    public Employee toEntity(EmployeeRequest request) {
        return modelMapper.map(request, Employee.class);
    }

    public EmployeeResponse toResponse(Employee employee) {
        return modelMapper.map(employee, EmployeeResponse.class);
    }
}
