
package com.workflowx.security;

import com.workflowx.service.JwtService;
import io.jsonwebtoken.Claims;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        return path.equals("/api/health")
                || path.startsWith("/api/auth/")
                || (method.equals(HttpMethod.POST.name())
                    && path.equals("/api/tenants"))
                || (method.equals(HttpMethod.POST.name())
                    && path.equals("/api/users/register"));
    }

    private void unauthorized(HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(
            "{\"status\":401,\"error\":\"Unauthorized\","
            + "\"message\":\"A valid authentication token is required\"}"
        );
    }
    @Override
protected boolean shouldNotFilterErrorDispatch() {
    return true;
}

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        // Allow explicitly public endpoints without a token
        if (isPublicEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Protected endpoints must have a Bearer token
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")
                || authorizationHeader.length() <= 7) {

            unauthorized(response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        try {
            Claims claims = jwtService.extractAllClaims(token);

            Long userId = claims.get("userId", Long.class);
            Long tenantId = claims.get("tenantId", Long.class);
            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            if (userId == null || tenantId == null
                    || email == null || role == null) {
                unauthorized(response);
                return;
            }

            JwtUserPrincipal principal = new JwtUserPrincipal(
                    userId, email, tenantId, role
            );

            var authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + role)
            );

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            principal, null, authorities
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (Exception exception) {
            unauthorized(response);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
