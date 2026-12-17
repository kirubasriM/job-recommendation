package com.titu.job_recommendation.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Authenticates incoming requests carrying a valid "Authorization: Bearer <token>" header.
 */
@Component
public class BearerTokenAuthFilter extends OncePerRequestFilter {

    private final ObjectProvider<TokenSessionService> tokenSessionServiceProvider;

    public BearerTokenAuthFilter(ObjectProvider<TokenSessionService> tokenSessionServiceProvider) {
        this.tokenSessionServiceProvider = tokenSessionServiceProvider;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String rawToken = extractBearerToken(request);
        TokenSessionService sessionService = tokenSessionServiceProvider.getIfAvailable();

        if (rawToken != null && sessionService != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            sessionService.authenticate(rawToken).ifPresent(principal -> {
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        principal,
                        rawToken,
                        List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            });
        }

        filterChain.doFilter(request, response);
    }

    public static String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        String token = header.substring("Bearer ".length()).trim();
        return token.isEmpty() ? null : token;
    }
}
