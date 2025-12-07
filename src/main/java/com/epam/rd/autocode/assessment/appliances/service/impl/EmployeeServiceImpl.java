package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.EmployeeResponse;
import com.epam.rd.autocode.assessment.appliances.exception.CanNotDeleteEmployeeException;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper mapper;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @LogQuery("Get All EmployeeResponse")
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @LogQuery("Get All EmployeeResponse Paginated")
    public Page<EmployeeResponse> getPaginated(int page, int size) {
        return employeeRepository.findAll(PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @LogQuery("Get EmployeeResponse By ID")
    public EmployeeResponse getById(Long id) {
        return mapper.toResponse(employeeRepository.findById(id).orElseThrow(() ->
                new EmployeeNotFoundException(id, "find")));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @LogQuery("Save EmployeeRequest")
    public void save(EmployeeRequest employee) {
        employeeRepository.save(mapper.toEntity(employee));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @LogQuery("Delete EmployeeResponse By ID")
    public void delete(Long id) {
        if (employeeRepository.existsById(id)) {
            try {
                employeeRepository.deleteById(id);
            } catch (DataIntegrityViolationException ex) {
                throw new CanNotDeleteEmployeeException(id);
            }
        } else {
            throw new EmployeeNotFoundException(id, "delete");
        }
    }

}
