package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {
    private static final long ID = 1L;
    private static final long ID_2 = 2L;
    private static final String NAME = "Test";
    private static final String EMAIL = "test@gmail.com";
    private static final String ANOTHER_EMAIL = "test2@gmail.com";
    private static final String PASSWORD = "pass";
    private static final String CARD = "1111";

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private ClientMapper mapper;

    @InjectMocks
    private ClientServiceImpl clientService;

    @Test
    void getAll() {
        final Client first = new Client(ID, NAME, EMAIL, PASSWORD, CARD);
        final Client second = new Client(ID_2, NAME, ANOTHER_EMAIL, PASSWORD, CARD);
        final ClientResponse firstResponse = new ClientResponse();
        final ClientResponse secondResponse = new ClientResponse();

        when(clientRepository.findAll()).thenReturn(List.of(first, second));
        when(mapper.toResponse(first)).thenReturn(firstResponse);
        when(mapper.toResponse(second)).thenReturn(secondResponse);

        final List<ClientResponse> actual = clientService.getAll();

        assertEquals(List.of(firstResponse, secondResponse), actual);
        verify(clientRepository).findAll();
        verify(mapper).toResponse(first);
        verify(mapper).toResponse(second);
    }

    @Test
    void getPaginated() {
        final Client client = new Client(ID, NAME, EMAIL, PASSWORD, CARD);
        final ClientResponse response = new ClientResponse();
        final PageRequest request = PageRequest.of(0, 2);
        final Page<Client> page = new PageImpl<>(List.of(client));

        when(clientRepository.findAll(request)).thenReturn(page);
        when(mapper.toResponse(client)).thenReturn(response);

        final Page<ClientResponse> actual = clientService.getPaginated(request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), actual.getContent());
        verify(clientRepository).findAll(request);
        verify(mapper).toResponse(client);
    }

    @Test
    void getById() {
        final Client client = new Client(ID, NAME, EMAIL, PASSWORD, CARD);
        final ClientResponse response = new ClientResponse();

        when(clientRepository.findById(ID)).thenReturn(Optional.of(client));
        when(mapper.toResponse(client)).thenReturn(response);

        final ClientResponse actual = clientService.getById(ID);

        assertEquals(response, actual);
        verify(clientRepository).findById(ID);
        verify(mapper).toResponse(client);
    }

    @Test
    void getByIdThrowsWhenNotExists() {
        when(clientRepository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.getById(ID));
        verify(clientRepository).findById(ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveClient() {
        final ClientRequest request = new ClientRequest(NAME, EMAIL, PASSWORD, CARD);
        final Client entity = new Client(ID, NAME, EMAIL, PASSWORD, CARD);

        when(mapper.toEntity(request)).thenReturn(entity);

        clientService.save(request);

        verify(mapper).toEntity(request);
        verify(clientRepository).save(entity);
    }

    @Test
    void deleteThrowsWhenClientHasOrders() {
        when(ordersRepository.existsByClient_Id(ID)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> clientService.delete(ID));
        verify(ordersRepository).existsByClient_Id(ID);
        verifyNoInteractions(mapper);
        verify(clientRepository, never()).existsById(anyLong());
        verify(clientRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteClient() {
        when(ordersRepository.existsByClient_Id(ID)).thenReturn(false);
        when(clientRepository.existsById(ID)).thenReturn(true);

        clientService.delete(ID);

        verify(ordersRepository).existsByClient_Id(ID);
        verify(clientRepository).existsById(ID);
        verify(clientRepository).deleteById(ID);
    }

    @Test
    void deleteClientThrowsWhenNotExists() {
        when(ordersRepository.existsByClient_Id(ID)).thenReturn(false);
        when(clientRepository.existsById(ID)).thenReturn(false);

        assertThrows(ClientNotFoundException.class, () -> clientService.delete(ID));
        verify(ordersRepository).existsByClient_Id(ID);
        verify(clientRepository).existsById(ID);
        verify(clientRepository, never()).deleteById(anyLong());
    }

    @Test
    void getByEmail() {
        final Client client = new Client(ID, NAME, EMAIL, PASSWORD, CARD);
        final ClientResponse response = new ClientResponse();

        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));
        when(mapper.toResponse(client)).thenReturn(response);

        final ClientResponse actual = clientService.getByEmail(EMAIL);

        assertEquals(response, actual);
        verify(clientRepository).findByEmail(EMAIL);
        verify(mapper).toResponse(client);
    }

    @Test
    void getByEmailThrowsWhenNotExists() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.getByEmail(EMAIL));
        verify(clientRepository).findByEmail(EMAIL);
        verifyNoInteractions(mapper);
    }
}
