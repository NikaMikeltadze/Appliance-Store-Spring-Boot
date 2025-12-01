package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;

import java.util.List;

public interface ManufacturerService {
    List<ManufacturerDTO> getAll();

    ManufacturerDTO getById(Long id);

    void save(ManufacturerDTO manufacturer);

    void delete(Long id);

    boolean exists(Long id);
}
