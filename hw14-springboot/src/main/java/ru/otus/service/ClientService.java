package ru.otus.service;

import java.util.List;
import ru.otus.domain.Client;

public interface ClientService {

    Client create(String name, String street, String phones);

    List<Client> findAll();
}
