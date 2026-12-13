package app.security;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.web.filter.OncePerRequestFilter;

import app.dto.LoginRequest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

public class LoginValidationFilter extends OncePerRequestFilter {

    private final Validator validator;

    public LoginValidationFilter(Validator validator) {
        this.validator = validator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (!isLoginPost(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(request.getParameter("username"));
        loginRequest.setPassword(request.getParameter("password"));

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        if (violations.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<LoginRequest> violation : violations) {
            errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        LoginRequest safeRequest = new LoginRequest();
        safeRequest.setUsername(loginRequest.getUsername());

        HttpSession session = request.getSession();
        session.setAttribute("loginRequest", safeRequest);
        session.setAttribute("loginErrors", errors);

        response.sendRedirect(request.getContextPath() + "/login");
    }

    private boolean isLoginPost(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return "POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(path);
    }
}
