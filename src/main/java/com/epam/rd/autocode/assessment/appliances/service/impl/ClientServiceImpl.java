package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.LogQuery;
import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper mapper;
    private final OrdersRepository ordersRepository;

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Get All ClientResponse")
    public List<ClientResponse> getAll() {
        return clientRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Get All ClientResponse Paginated")
    public Page<ClientResponse> getPaginated(int page, int size) {
        return clientRepository.findAll(PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Get ClientResponse By ID")
    public ClientResponse getById(Long id) {
        return mapper.toResponse(clientRepository.findById(id).orElseThrow(() ->
                new ClientNotFoundException(id, "find")));
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Save ClientRequest")
    public void save(ClientRequest client) {
        clientRepository.save(mapper.toEntity(client));
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @LogQuery("Delete Client By ID")
    public void delete(Long id) {

        if (ordersRepository.existsByClient_Id(id)) {
            throw new IllegalStateException("Client with id " + id + " has existing orders and can NOT be deleted");
        } else if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
        } else {
            throw new ClientNotFoundException(id, "delete");
        }
    }

    @Override
    public ClientResponse getByEmail(String email) {
        return clientRepository.findByEmail(email).map(mapper::toResponse).orElseThrow(() -> new ClientNotFoundException(email, "find"));
    }
}
