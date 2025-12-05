package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ManufacturerService {
    List<ManufacturerDTO> getAll();

    Page<ManufacturerDTO> getPaginated(int page, int size);

    ManufacturerDTO getById(Long id);

    void save(ManufacturerDTO manufacturer);

    void delete(Long id);

    boolean exists(Long id);
}
