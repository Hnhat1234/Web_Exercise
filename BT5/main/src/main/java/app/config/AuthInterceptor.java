package app.config;

import java.io.IOException;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object userId = session == null ? null : session.getAttribute("userId");
        String contextPath = request.getContextPath();

        if (userId == null) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }

        String path = request.getRequestURI().substring(contextPath.length());
        if (path.startsWith("/admin") && !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(contextPath + "/home");
            return false;
        }

        return true;
    }
}
