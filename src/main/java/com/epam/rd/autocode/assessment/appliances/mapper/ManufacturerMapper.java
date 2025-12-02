package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class ManufacturerMapper {

    private final ModelMapper modelMapper;

    public ManufacturerMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public ManufacturerDTO toDTO(Manufacturer manufacturer) {
        return modelMapper.map(manufacturer, ManufacturerDTO.class);
    }

    public Manufacturer toEntity(ManufacturerDTO manufacturerDTO) {
        return modelMapper.map(manufacturerDTO, Manufacturer.class);
    }
}
