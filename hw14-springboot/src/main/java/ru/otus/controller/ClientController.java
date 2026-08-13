package ru.otus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.otus.service.ClientService;

@Controller
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping({"/", "/clients"})
    public String clientsPage(Model model) {
        model.addAttribute("clients", clientService.findAll());
        return "clients";
    }

    @PostMapping("/clients")
    public String createClient(
            @RequestParam String name,
            @RequestParam(required = false) String street,
            @RequestParam(required = false) String phones,
            Model model) {
        try {
            clientService.create(name, street, phones);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("clients", clientService.findAll());
            return "clients";
        }
        return "redirect:/clients";
    }
}
