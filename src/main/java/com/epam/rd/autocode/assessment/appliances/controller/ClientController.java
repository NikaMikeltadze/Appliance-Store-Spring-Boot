package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.ClientRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ClientResponse;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController extends BaseController {
    private final ClientServiceImpl clientService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public String clients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<ClientResponse> clients = clientService.getPaginated(page, size);
        model.addAttribute("clients", clients);
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", clients.getTotalPages());
        model.addAttribute("size", size);
        return "client/clients";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("client", new ClientRequest());
        return "client/newClient";
    }

    @PostMapping("add-client")
    public String addClient(
            @Valid @ModelAttribute("client") ClientRequest client,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            client.setPassword(client.getPassword());
            model.addAttribute("client", client);
            return "client/newClient";
        }

        client.setPassword(passwordEncoder.encode(client.getPassword()));
        clientService.save(client);
        return "redirect:/clients";
    }

    @PostMapping("delete/{id}")
    public String delete(@PathVariable Long id) {
        clientService.delete(id);
        return "redirect:/clients";
    }

}
