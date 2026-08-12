package ru.otus.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import ru.otus.crm.model.Address;
import ru.otus.crm.model.Client;
import ru.otus.crm.model.Phone;
import ru.otus.crm.service.DBServiceClient;
import ru.otus.helpers.TemplateProcessor;

public class ClientsServlet extends HttpServlet {

    private static final String CLIENTS_PAGE_TEMPLATE = "clients.ftlh";

    private final transient TemplateProcessor templateProcessor;
    private final transient DBServiceClient dbServiceClient;

    public ClientsServlet(TemplateProcessor templateProcessor, DBServiceClient dbServiceClient) {
        this.templateProcessor = templateProcessor;
        this.dbServiceClient = dbServiceClient;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        renderClientsPage(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var name = trimToNull(request.getParameter("name"));
        if (name == null) {
            renderClientsPage(request, response, "Имя клиента обязательно");
            return;
        }

        var street = trimToNull(request.getParameter("street"));
        var address = street == null ? null : new Address(null, street);
        var phones = parsePhones(request.getParameter("phones"));

        dbServiceClient.saveClient(new Client(null, name, address, phones));
        response.sendRedirect("/clients");
    }

    private void renderClientsPage(HttpServletRequest request, HttpServletResponse response, String error)
            throws IOException {
        var pageVariables = new HashMap<String, Object>();
        pageVariables.put("clients", dbServiceClient.findAll());
        pageVariables.put("user", request.getSession().getAttribute(LoginServlet.USER_SESSION_ATTRIBUTE));
        if (error != null) {
            pageVariables.put("error", error);
        }
        response.setContentType("text/html; charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().println(templateProcessor.getPage(CLIENTS_PAGE_TEMPLATE, pageVariables));
    }

    private List<Phone> parsePhones(String phonesParam) {
        if (trimToNull(phonesParam) == null) {
            return List.of();
        }
        List<Phone> phones = new ArrayList<>();
        Arrays.stream(phonesParam.split(","))
                .map(String::trim)
                .filter(number -> !number.isEmpty())
                .forEach(number -> phones.add(new Phone(null, number)));
        return phones;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
