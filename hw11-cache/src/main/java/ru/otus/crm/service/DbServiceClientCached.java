package ru.otus.crm.service;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.cachehw.HwCache;
import ru.otus.crm.model.Client;

public class DbServiceClientCached implements DBServiceClient {
    private static final Logger log = LoggerFactory.getLogger(DbServiceClientCached.class);

    private final DBServiceClient dbServiceClient;
    private final HwCache<String, Client> cache;

    public DbServiceClientCached(DBServiceClient dbServiceClient, HwCache<String, Client> cache) {
        if (dbServiceClient == null || cache == null) {
            throw new IllegalArgumentException("Все зависимости обязательны");
        }
        this.dbServiceClient = dbServiceClient;
        this.cache = cache;
    }

    @Override
    public Client saveClient(Client client) {
        var savedClient = dbServiceClient.saveClient(client);
        cache.put(cacheKey(savedClient.getId()), savedClient.clone());
        return savedClient;
    }

    @Override
    public Optional<Client> getClient(long id) {
        var key = cacheKey(id);
        var cachedClient = cache.get(key);
        if (cachedClient != null) {
            log.debug("клиент найден в кэше, id:{}", id);
            return Optional.of(cachedClient.clone());
        }
        var clientFromDb = dbServiceClient.getClient(id);
        clientFromDb.ifPresent(client -> cache.put(key, client.clone()));
        return clientFromDb;
    }

    @Override
    public List<Client> findAll() {
        var clients = dbServiceClient.findAll();
        clients.forEach(client -> cache.put(cacheKey(client.getId()), client.clone()));
        return clients;
    }

    private String cacheKey(Long id) {
        return "Client:" + id;
    }
}
