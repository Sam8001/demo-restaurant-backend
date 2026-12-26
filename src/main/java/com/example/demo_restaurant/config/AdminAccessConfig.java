package com.example.demo_restaurant.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration
public class AdminAccessConfig implements WebMvcConfigurer, HandlerInterceptor {
    private final String accessKey;

    public AdminAccessConfig(@Value("${admin.access-key:}") String accessKey) {
        this.accessKey = accessKey;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/admin/**");
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                if ("GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod())) {
                    return true;
                }
                return AdminAccessConfig.this.preHandle(request, response, handler);
            }
        }).addPathPatterns("/api/categories", "/api/categories/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String supplied = request.getHeader("X-Admin-Key");
        if (!isAuthorized(supplied)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Der Admin-Zugangsschlüssel fehlt oder ist ungültig.");
        }
        return true;
    }

    public boolean isAuthorized(String supplied) {
        return !accessKey.isBlank() && supplied != null && MessageDigest.isEqual(
                accessKey.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }
}