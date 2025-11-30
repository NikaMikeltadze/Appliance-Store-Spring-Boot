package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;

import java.util.List;

public interface ClientService {
    List<ClientResponse> getAll();

    ClientResponse getById(Long id);

    void save(ClientRequest client);

    void delete(Long id);
}
