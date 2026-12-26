package com.example.userlab;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JwtFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    private final JwtService jwt;
    private final AuthMapper mapper;
    private final SecurityContextHolderStrategy strategy;

    public JwtFilter(JwtService jwt, AuthMapper mapper) {
        this.jwt = jwt;
        this.mapper = mapper;
        this.strategy = SecurityContextHolder.getContextHolderStrategy();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            try {
                String name = jwt.subject(h.substring(7));
                AuthAccount account = mapper.find(name);
                if (account != null && Boolean.TRUE.equals(account.enabled())) {
                    var authorities = mapper.permissions(name).stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList();
                    SecurityContext context = strategy.createEmptyContext();
                    context.setAuthentication(new UsernamePasswordAuthenticationToken(name, null, authorities));
                    strategy.setContext(context);
                }
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
                log.warn("JWT rejected: {}", e.getClass().getSimpleName());
                strategy.clearContext();
            } catch (Exception e) {
                log.warn("JWT filter failed: {}", e.getClass().getSimpleName());
                strategy.clearContext();
            }
        }
        chain.doFilter(req, res);
    }
}
