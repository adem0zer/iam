package com.adem.iam.filter;


import com.adem.iam.context.UserContext;
import com.adem.iam.helper.JwtHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {
    private final JwtHelper jwtHelper;
    private final UserContext userContext;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                String username = jwtHelper.extractUsername(token);
                if (username != null && !jwtHelper.isTokenExpired(token)) {
                    List<String> roles = jwtHelper.extractClaim(token, claims -> claims.get("roles", List.class));
                    String email = jwtHelper.extractClaim(token, claims -> claims.get("email", String.class));
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(username, null, roles.stream().map(r -> (GrantedAuthority) () -> r).toList());

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    userContext.setUsername(username);
                    userContext.setEmail(email);
                    userContext.setRoles(roles);
                    filterChain.doFilter(request, response);
                    return;
                }

            } catch (Exception ex) {
               log.error("Invalid jwt: " + ex.getMessage());
            }
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
        response.getWriter().write("Invalid or expired token");
    }
}


