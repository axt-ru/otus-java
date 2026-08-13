package ru.otus.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import ru.otus.auth.UserAuthService;
import ru.otus.helpers.TemplateProcessor;

public class LoginServlet extends HttpServlet {

    public static final String USER_SESSION_ATTRIBUTE = "user";
    private static final String LOGIN_PAGE_TEMPLATE = "login.ftlh";

    private final transient TemplateProcessor templateProcessor;
    private final transient UserAuthService userAuthService;

    public LoginServlet(TemplateProcessor templateProcessor, UserAuthService userAuthService) {
        this.templateProcessor = templateProcessor;
        this.userAuthService = userAuthService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        renderLoginPage(response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var login = request.getParameter("login");
        var password = request.getParameter("password");

        if (userAuthService.authenticate(login, password)) {
            var session = request.getSession(true);
            session.setAttribute(USER_SESSION_ATTRIBUTE, login);
            response.sendRedirect("/clients");
            return;
        }
        renderLoginPage(response, "Неверный логин или пароль");
    }

    private void renderLoginPage(HttpServletResponse response, String error) throws IOException {
        var pageVariables = new HashMap<String, Object>();
        if (error != null) {
            pageVariables.put("error", error);
        }
        response.setContentType("text/html; charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().println(templateProcessor.getPage(LOGIN_PAGE_TEMPLATE, pageVariables));
    }
}
