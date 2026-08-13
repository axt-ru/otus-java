package ru.otus.service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.domain.Address;
import ru.otus.domain.Client;
import ru.otus.domain.Phone;
import ru.otus.repository.ClientRepository;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    @Transactional
    public Client create(String name, String street, String phones) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя клиента обязательно");
        }
        var address = street == null || street.isBlank() ? null : new Address(street.trim());
        return clientRepository.save(new Client(name.trim(), address, parsePhones(phones)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    private Set<Phone> parsePhones(String phones) {
        if (phones == null || phones.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(phones.split(","))
                .map(String::trim)
                .filter(number -> !number.isEmpty())
                .map(Phone::new)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
