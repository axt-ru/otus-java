package ru.otus.server;

import jakarta.servlet.DispatcherType;
import java.util.EnumSet;
import org.eclipse.jetty.ee10.servlet.FilterHolder;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.auth.UserAuthService;
import ru.otus.crm.service.DBServiceClient;
import ru.otus.helpers.TemplateProcessor;
import ru.otus.servlet.AuthorizationFilter;
import ru.otus.servlet.ClientsServlet;
import ru.otus.servlet.LoginServlet;
import ru.otus.servlet.LogoutServlet;

public class WebServer {
    private static final Logger log = LoggerFactory.getLogger(WebServer.class);

    private final int port;
    private final Server server;

    public WebServer(
            int port,
            DBServiceClient dbServiceClient,
            TemplateProcessor templateProcessor,
            UserAuthService userAuthService) {
        this.port = port;
        this.server = new Server();

        var connector = new ServerConnector(server);
        connector.setPort(port);
        server.addConnector(connector);

        var context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");

        context.addServlet(new ServletHolder(new LoginServlet(templateProcessor, userAuthService)), "/");
        context.addServlet(new ServletHolder(new LogoutServlet()), "/logout");
        context.addServlet(new ServletHolder(new ClientsServlet(templateProcessor, dbServiceClient)), "/clients/*");

        context.addFilter(
                new FilterHolder(new AuthorizationFilter()), "/clients/*", EnumSet.of(DispatcherType.REQUEST));

        server.setHandler(context);
    }

    public void start() throws Exception {
        server.start();
        log.info("Сервер запущен: http://localhost:{}/", port);
    }

    public void join() throws InterruptedException {
        server.join();
    }

    public void stop() throws Exception {
        server.stop();
    }
}
