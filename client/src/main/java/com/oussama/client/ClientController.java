package com.oussama.client;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private static final List<Client> CLIENTS = List.of(
            new Client(1L, "Oussama", "Ait", "oussama@example.com"),
            new Client(2L, "Amal", "Bennani", "amal@example.com"));

    @GetMapping
    public List<Client> findAll() {
        return CLIENTS;
    }

    @GetMapping("/{id}")
    public Client findById(@PathVariable Long id) {
        return CLIENTS.stream()
                .filter(client -> client.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ClientNotFoundException(id));
    }
}
