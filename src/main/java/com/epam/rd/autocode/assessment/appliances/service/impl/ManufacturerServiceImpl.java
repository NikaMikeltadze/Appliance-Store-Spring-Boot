package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.CannotDeleteManufacturerException;
import com.epam.rd.autocode.assessment.appliances.exception.ManufacturerNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.NonUniqueManufacturerException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManufacturerServiceImpl implements ManufacturerService {
    private final ManufacturerRepository repository;
    private final ManufacturerMapper mapper;
    private final ApplianceRepository applianceRepository;


    @Override

    @LogQuery("Get All Manufacturers")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public List<ManufacturerDTO> getAll() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @LogQuery("Get All Manufacturers Paginated")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public Page<ManufacturerDTO> getPaginated(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).map(mapper::toDTO);
    }

    @Override
    @LogQuery("Get Manufacturer By ID")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public ManufacturerDTO getById(Long id) {
        return mapper.toDTO(repository.findById(id).orElseThrow(() ->
                new ManufacturerNotFoundException(id, "find")));
    }

    @Override
    @LogQuery("Save Manufacturer")
    @PreAuthorize("hasRole('ADMIN')")
    public void save(ManufacturerDTO manufacturer) {
        if (repository.existsByName(manufacturer.getName())) {
            throw new NonUniqueManufacturerException(manufacturer.getName());
        }
        repository.save(mapper.toEntity(manufacturer));
    }

    @Override
    @LogQuery("Delete Manufacturer By ID")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        if (repository.existsById(id)) {
            if (applianceRepository.existsByManufacturerId(id)) {
                throw new CannotDeleteManufacturerException("Manufacturer has appliances");
            }

            repository.deleteById(id);
        } else {
            throw new ManufacturerNotFoundException(id, "delete");
        }
    }

    @Override
    @LogQuery("Check If Manufacturer Exists")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public boolean exists(Long id) {
        return repository.existsById(id);
    }
}
