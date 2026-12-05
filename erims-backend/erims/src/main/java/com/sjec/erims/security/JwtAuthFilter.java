package com.sjec.erims.security;

import com.sjec.erims.domain.User;
import com.sjec.erims.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    public static final String AUTH_ERROR = "authError";

    private final JwtService jwtService;
    private final UserRepository users;

    public JwtAuthFilter(JwtService jwtService, UserRepository users) {
        this.jwtService = jwtService;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                // Re-check the user on each request so disabled accounts and role changes take effect at once.
                User u = users.findById(Long.valueOf(claims.getSubject())).filter(User::isActive).orElse(null);
                if (u == null) {
                    req.setAttribute(AUTH_ERROR, "Invalid or expired token");
                } else {
                    AuthUser principal = new AuthUser(u.getId(), u.getUsername(), u.getRole().getName());
                    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                            principal, null, List.of(new SimpleGrantedAuthority(principal.role()))));
                }
            } catch (JwtException | IllegalArgumentException e) {
                req.setAttribute(AUTH_ERROR, "Invalid or expired token");
            }
        }
        chain.doFilter(req, res);
    }
}
