package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ClientService {
    List<ClientResponse> getAll();

    Page<ClientResponse> getPaginated(int page, int size);

    ClientResponse getById(Long id);

    void save(ClientRequest client);

    void delete(Long id);

    ClientResponse getByEmail(String email);
}
