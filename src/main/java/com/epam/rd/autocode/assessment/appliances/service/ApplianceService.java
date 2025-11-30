package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;

import java.util.List;

public interface ApplianceService {
    List<ApplianceResponse> getAll();

    ApplianceResponse getById(Long id);

    void save(ApplianceRequest appliance);

    void delete(Long id);
}
