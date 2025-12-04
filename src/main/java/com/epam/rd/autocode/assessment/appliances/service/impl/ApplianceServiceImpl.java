package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository repository;
    private final ApplianceMapper mapper;

    @Override
    @LogQuery("Get All ApplianceResponse")
    public List<ApplianceResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @LogQuery("Get ApplianceResponse by ID")
    public ApplianceResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id).orElseThrow(() ->
                new ApplianceNotFoundException(id, "find")));
    }

    @Override
    @LogQuery("Save ApplianceRequest")
    public void save(ApplianceRequest appliancerequest) {
        Appliance appliance = mapper.toEntity(appliancerequest);
        repository.save(appliance);
    }

    @Override
    @LogQuery("Delete Appliance by ID")
    public void delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
        } else {
            throw new ApplianceNotFoundException(id, "delete");
        }
    }

}
