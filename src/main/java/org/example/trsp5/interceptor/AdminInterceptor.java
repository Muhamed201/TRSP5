package org.example.trsp5.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null || userIdHeader.isBlank()) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Missing X-User-Id header");
            return false;
        }

        try {
            Integer.parseInt(userIdHeader.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid X-User-Id header");
            return false;
        }

        String roleHeader = request.getHeader("X-User-Role");
        if (roleHeader == null || !roleHeader.trim().equals("admin")) {
            response.sendError(HttpStatus.FORBIDDEN.value(), "Admin access required");
            return false;
        }

        return true;
    }
}
