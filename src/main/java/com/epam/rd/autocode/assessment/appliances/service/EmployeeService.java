package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface EmployeeService {
    List<EmployeeResponse> getAll();

    Page<EmployeeResponse> getPaginated(int page, int size);

    EmployeeResponse getById(Long id);

    void save(EmployeeRequest employee);

    void delete(Long id);

}
