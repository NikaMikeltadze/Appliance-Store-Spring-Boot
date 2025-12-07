package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ManufacturerNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplianceMapper {
    private final ModelMapper modelMapper;
    private final ManufacturerRepository manufacturerRepository;
    private final ManufacturerMapper manufacturerMapper;

    public Appliance toEntity(ApplianceRequest applianceRequest) {
        Appliance appliance = modelMapper.map(applianceRequest, Appliance.class);
        appliance.setManufacturer(manufacturerRepository.findById(applianceRequest.getManufacturerId()).orElseThrow(() -> new ManufacturerNotFoundException(applianceRequest.getManufacturerId(), "find")));

        return appliance;
    }

    public ApplianceResponse toResponse(Appliance appliance) {
        ApplianceResponse applianceResponse = modelMapper.map(appliance, ApplianceResponse.class);
        applianceResponse.setManufacturer(manufacturerMapper.toDTO(appliance.getManufacturer()));

        return applianceResponse;
    }
}
