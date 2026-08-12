package ru.otus.demo;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.cachehw.HwCache;
import ru.otus.cachehw.HwListener;
import ru.otus.cachehw.MyCache;
import ru.otus.core.repository.DataTemplateHibernate;
import ru.otus.core.repository.HibernateUtils;
import ru.otus.core.sessionmanager.TransactionManagerHibernate;
import ru.otus.crm.dbmigrations.MigrationsExecutorFlyway;
import ru.otus.crm.model.Address;
import ru.otus.crm.model.Client;
import ru.otus.crm.model.Phone;
import ru.otus.crm.service.DBServiceClient;
import ru.otus.crm.service.DbServiceClientCached;
import ru.otus.crm.service.DbServiceClientImpl;

/** VM options: -Xmx256m -Xms256m */
public class CacheDemo {

    private static final Logger log = LoggerFactory.getLogger(CacheDemo.class);
    private static final String HIBERNATE_CFG_FILE = "hibernate.cfg.xml";
    private static final int CLIENTS_COUNT = 100;

    public static void main(String[] args) {
        var configuration = new Configuration().configure(HIBERNATE_CFG_FILE);

        var dbUrl = configuration.getProperty("hibernate.connection.url");
        var dbUserName = configuration.getProperty("hibernate.connection.username");
        var dbPassword = configuration.getProperty("hibernate.connection.password");

        new MigrationsExecutorFlyway(dbUrl, dbUserName, dbPassword).executeMigrations();

        var sessionFactory =
                HibernateUtils.buildSessionFactory(configuration, Client.class, Address.class, Phone.class);
        var transactionManager = new TransactionManagerHibernate(sessionFactory);
        var clientTemplate = new DataTemplateHibernate<>(Client.class);

        DBServiceClient dbServiceClient = new DbServiceClientImpl(transactionManager, clientTemplate);

        HwCache<String, Client> cache = new MyCache<>();
        HwListener<String, Client> listener = new HwListener<String, Client>() {
            @Override
            public void notify(String key, Client value, String action) {
                log.debug("cache action:{}, key:{}", action, key);
            }
        };
        cache.addListener(listener);

        var cachedService = new DbServiceClientCached(dbServiceClient, cache);

        var ids = createClients(cachedService);

        log.info("=== чтение из базы ===");
        var dbTime = readAll(dbServiceClient, ids);
        log.info("без кэша: {} мс", dbTime);

        log.info("=== первое чтение через кэш: данные ещё не закэшированы ===");
        var firstRunTime = readAll(cachedService, ids);
        log.info("кэш пустой: {} мс", firstRunTime);

        log.info("=== повторное чтение через кэш ===");
        var cachedTime = readAll(cachedService, ids);
        log.info("из кэша: {} мс", cachedTime);

        log.info("итого: база {} мс, кэш {} мс", dbTime, cachedTime);

        eatMemory();

        log.info("=== чтение после нехватки памяти ===");
        var afterGcTime = readAll(cachedService, ids);
        log.info("после очистки кэша: {} мс", afterGcTime);

        cache.removeListener(listener);
        sessionFactory.close();
    }

    private static List<Long> createClients(DBServiceClient dbServiceClient) {
        List<Long> ids = new ArrayList<>(CLIENTS_COUNT);
        for (var idx = 0; idx < CLIENTS_COUNT; idx++) {
            var client = dbServiceClient.saveClient(new Client(
                    null,
                    "client-" + idx,
                    new Address(null, "street-" + idx),
                    List.of(new Phone(null, "phone-" + idx))));
            ids.add(client.getId());
        }
        log.info("создано клиентов: {}", ids.size());
        return ids;
    }

    private static long readAll(DBServiceClient dbServiceClient, List<Long> ids) {
        var startTime = System.currentTimeMillis();
        for (var id : ids) {
            dbServiceClient
                    .getClient(id)
                    .orElseThrow(() -> new IllegalStateException("Client not found, id:" + id));
        }
        return System.currentTimeMillis() - startTime;
    }

    @SuppressWarnings("java:S1215")
    private static void eatMemory() {
        log.info("=== создаём нагрузку на память ===");
        List<byte[]> ballast = new ArrayList<>();
        try {
            for (var idx = 0; idx < 100; idx++) {
                ballast.add(new byte[10 * 1024 * 1024]);
            }
        } catch (OutOfMemoryError error) {
            log.info("память закончилась, слабые ссылки очищены");
        }
        ballast.clear();
        System.gc();
    }
}
