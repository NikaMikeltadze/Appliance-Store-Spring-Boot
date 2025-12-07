package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    private static final long id = 1L;
    private static final String PASSWORD = "pass";

    @Mock
    private ClientServiceImpl clientService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ClientController controller;

    @Test
    void clientsPaginated() {
        Page<ClientResponse> page = new PageImpl<>(List.of(new ClientResponse()));
        when(clientService.getPaginated(0, 10)).thenReturn(page);
        String view = controller.clients(0, 10, model);

        assertEquals("client/clients", view);
        verify(clientService).getPaginated(0, 10);
        verify(model).addAttribute("clients", page);
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void addClient() {
        String view = controller.add(model);
        assertEquals("client/newClient", view);
        verify(model).addAttribute(eq("client"), any(ClientRequest.class));
    }

    @Test
    void addClientWithError() {
        ClientRequest request = new ClientRequest();
        when(bindingResult.hasErrors()).thenReturn(true);
        String view = controller.addClient(request, bindingResult, model);

        assertEquals("client/newClient", view);
        verify(bindingResult).hasErrors();
        verify(model).addAttribute("client", request);
        verifyNoInteractions(clientService);
    }

    @Test
    void addClientSuccess() {
        ClientRequest request = new ClientRequest();
        request.setPassword(PASSWORD);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn("encoded");

        String view = controller.addClient(request, bindingResult, model);
        assertEquals("redirect:/clients", view);
        verify(passwordEncoder).encode(PASSWORD);
        verify(clientService).save(request);
    }

    @Test
    void delete() {
        String view = controller.delete(id);
        assertEquals("redirect:/clients", view);
        verify(clientService).delete(id);
    }
}
