package com.eridt.gateway;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthenticationFIlter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (request.getMethod().equalsIgnoreCase("OPTIONS")) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();

        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/suberidts") && request.getMethod().equals("GET")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized, missing JWT token");
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validatejwtToken(token)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }

        String username = jwtUtil.getUserFromToken(token);
        Long userId = jwtUtil.extractUserId(token);

        HttpServletRequestWrapper wrappedRequest = new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                if ("X-Auth-User".equals(name)) {
                    return username;
                }
                if ("X-Auth-User-Id".equals(name)) {
                    return String.valueOf(userId);
                }
                return super.getHeader(name);
            }

            @Override
            public java.util.Enumeration<String> getHeaders(String name) {
                if ("X-Auth-User".equalsIgnoreCase(name))
                    return java.util.Collections.enumeration(java.util.Collections.singletonList(username));
                if ("X-Auth-User-Id".equalsIgnoreCase(name))
                    return java.util.Collections.enumeration(java.util.Collections.singletonList(String.valueOf(userId)));
                return super.getHeaders(name);
            }

            @Override
            public java.util.Enumeration<String> getHeaderNames() {
                java.util.List<String> names = java.util.Collections.list(super.getHeaderNames());
                names.add("X-Auth-User");
                names.add("X-Auth-User-Id");
                return java.util.Collections.enumeration(names);
            }
        };

        filterChain.doFilter(wrappedRequest, response);
    }
}
