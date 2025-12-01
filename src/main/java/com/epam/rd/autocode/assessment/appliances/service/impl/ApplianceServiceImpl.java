package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository repository;
    private final ManufacturerRepository manufacturerRepository;
    private final ModelMapper modelMapper;

    public ApplianceServiceImpl(ApplianceRepository repository, ManufacturerRepository manufacturerRepository, ModelMapper modelMapper) {
        this.repository = repository;
        this.manufacturerRepository = manufacturerRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<ApplianceResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::entityToResp)
                .collect(Collectors.toList());
    }

    @Override
    public ApplianceResponse getById(Long id) {
        return entityToResp(repository.findById(id).orElse(null));
    }

    @Override
    public void save(ApplianceRequest appliancerequest) {
        Appliance appliance = reqToEntity(appliancerequest);
        repository.save(appliance);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Appliance reqToEntity(ApplianceRequest applianceRequest) {
        Appliance appliance = new Appliance();

        Manufacturer manufacturer = manufacturerRepository.findById(applianceRequest.getManufacturerId()).orElse(null);
        if (manufacturer == null) throw new IllegalArgumentException("Invalid Manufacturer");

        //map manually
        appliance.setName(applianceRequest.getName());
        appliance.setCategory(Category.valueOf(applianceRequest.getCategory()));
        appliance.setModel(applianceRequest.getModel());
        appliance.setManufacturer(manufacturer);
        appliance.setPowerType(PowerType.valueOf(applianceRequest.getPowerType()));
        appliance.setCharacteristic(applianceRequest.getCharacteristic());
        appliance.setDescription(applianceRequest.getDescription());
        appliance.setPrice(applianceRequest.getPrice());
        appliance.setPower(applianceRequest.getPower());
        appliance.setPrice(applianceRequest.getPrice());

        return appliance;
    }

    public ApplianceResponse entityToResp(Appliance appliance) {
        return modelMapper.map(appliance, ApplianceResponse.class);
    }
}
