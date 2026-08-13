package ru.otus.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var httpRequest = (HttpServletRequest) request;
        var session = httpRequest.getSession(false);

        if (session != null && session.getAttribute(LoginServlet.USER_SESSION_ATTRIBUTE) != null) {
            chain.doFilter(request, response);
            return;
        }
        ((HttpServletResponse) response).sendRedirect("/");
    }
}
