package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper mapper;

    @Override
    @LogQuery("Get All ClientResponse")
    public List<ClientResponse> getAll() {
        return clientRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @LogQuery("Get ClientResponse By ID")
    public ClientResponse getById(Long id) {
        return mapper.toResponse(clientRepository.findById(id).orElseThrow(() ->
                new ClientNotFoundException(id, "find")));
    }

    @Override
    @LogQuery("Save ClientRequest")
    public void save(ClientRequest client) {
        clientRepository.save(mapper.toEntity(client));
    }

    @Override
    @LogQuery("Delete Client By ID")
    public void delete(Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
        } else {
            throw new ClientNotFoundException(id, "delete");
        }
    }
}
