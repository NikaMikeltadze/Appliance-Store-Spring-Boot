package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ManufacturerNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.NonUniqueManufacturerException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManufacturerServiceImpl implements ManufacturerService {
    private final ManufacturerRepository repository;
    private final ManufacturerMapper mapper;


    @Override
    public List<ManufacturerDTO> getAll() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ManufacturerDTO getById(Long id) {
        return mapper.toDTO(repository.findById(id).orElseThrow(() ->
                new ManufacturerNotFoundException(id, "find")));
    }

    @Override
    public void save(ManufacturerDTO manufacturer) {
        if (repository.existsByName(manufacturer.getName())) {
            throw new NonUniqueManufacturerException(manufacturer.getName());
        }
        repository.save(mapper.toEntity(manufacturer));
    }

    @Override
    public void delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
        } else {
            throw new ManufacturerNotFoundException(id, "delete");
        }
    }

    @Override
    public boolean exists(Long id) {
        return repository.existsById(id);
    }
}
