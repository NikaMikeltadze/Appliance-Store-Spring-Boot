package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ModelMapper modelMapper) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<ClientResponse> getAll() {
        return clientRepository.findAll()
                .stream()
                .map(this::entityToResp)
                .collect(Collectors.toList());
    }

    @Override
    public ClientResponse getById(Long id) {
        return entityToResp(clientRepository.findById(id).orElse(null));
    }

    @Override
    public void save(ClientRequest client) {
        clientRepository.save(reqToEntity(client));
    }

    @Override
    public void delete(Long id) {
        clientRepository.deleteById(id);
    }

    private ClientResponse entityToResp(Client client) {
        return modelMapper.map(client, ClientResponse.class);
    }

    private Client reqToEntity(ClientRequest client) {
        return modelMapper.map(client, Client.class);
    }
}
