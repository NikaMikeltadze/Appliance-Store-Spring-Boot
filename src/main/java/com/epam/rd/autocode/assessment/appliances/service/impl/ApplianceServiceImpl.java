package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.CanNotDeleteAppliance;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository repository;
    private final ApplianceMapper mapper;

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    @LogQuery("Get All ApplianceResponse")
    public List<ApplianceResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ApplianceResponse> getPaginated(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by("name")))
                .map(mapper::toResponse);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Get ApplianceResponse by ID")
    public ApplianceResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id).orElseThrow(() ->
                new ApplianceNotFoundException(id, "find")));
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Save ApplianceRequest")
    public void save(ApplianceRequest appliancerequest) {
        Appliance appliance = mapper.toEntity(appliancerequest);
        repository.save(appliance);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Delete Appliance by ID")
    public void delete(Long id) {
        if (repository.existsById(id)) {
            try {
                repository.deleteById(id);
            } catch (DataIntegrityViolationException ex) {
                throw new CanNotDeleteAppliance(id);
            }
        } else {
            throw new ApplianceNotFoundException(id, "delete");
        }
    }

}
