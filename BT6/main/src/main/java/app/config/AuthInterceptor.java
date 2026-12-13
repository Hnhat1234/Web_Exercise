package app.config;

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import app.security.AppUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        String contextPath = request.getContextPath();
        if (!authenticated) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            AppUserDetails user = (AppUserDetails) authentication.getPrincipal();
            session = request.getSession();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole().name());
            session.setAttribute("avatarUrl", user.getAvatarUrl());
        }

        String path = request.getRequestURI().substring(contextPath.length());
        if (path.startsWith("/admin") && !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(contextPath + "/home");
            return false;
        }

        return true;
    }
}
