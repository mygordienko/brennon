package com.mygordienko.brennon.core.auth.adapter.web;

import java.io.IOException;
import java.util.List;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * NOTE: Spring Security resolves the CSRF token lazily, while Spring Session cannot create a
 * session after the response has been committed. Large pages can fill the response buffer before
 * Thymeleaf touches the token, which fails when the token tries to create a session. Resolve the
 * token before rendering instead.
 */
public class CsrfTokenEagerInitializationFilter extends OncePerRequestFilter {

    private static final List<String> SKIPPED_PATH_PREFIXES = List.of(
            "/css/", "/dist/", "/js/", "/images/", "/svg/", "/api/", "/actuator/");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return SKIPPED_PATH_PREFIXES.stream().anyMatch(uri::startsWith) || uri.equals("/favicon.ico");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        filterChain.doFilter(request, response);
    }
}
