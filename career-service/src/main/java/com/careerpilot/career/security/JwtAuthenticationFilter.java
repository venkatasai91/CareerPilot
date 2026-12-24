
package com.careerpilot.career.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.careerpilot.career.client.UserServiceClient;
import com.careerpilot.career.dto.UserProfileResponseDto;

import feign.FeignException;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserServiceClient userServiceClient;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserServiceClient userServiceClient) {

        this.jwtService = jwtService;
        this.userServiceClient = userServiceClient;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        // No JWT provided
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Step 1: Extract email from JWT
            String email = jwtService.extractEmail(token);

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // Step 2: Retrieve current user profile from User Service
                UserProfileResponseDto user =
                        userServiceClient.getCurrentUser(authHeader);

                // Step 3: Validate returned profile
                if (user == null ||
                        user.getRole() == null ||
                        user.getEmail() == null ||
                        !email.equals(user.getEmail())) {

                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                // Step 4: Validate role
                String role = user.getRole();

                if (!role.equals("ADMIN") && !role.equals("USER")) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                // Step 5: Create Spring Security authentication
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
		new AuthenticatedUserPrincipal(user.getId(), user.getEmail()),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                // Step 6: Store authentication
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (FeignException exception) {

            // User Service rejected the token
            if (exception.status() == 401 ||
                    exception.status() == 403) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            } else {

                // User Service unavailable or another remote failure
                response.setStatus(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE
                );
            }

            return;

        } catch (JwtException | IllegalArgumentException exception) {

            // Invalid or expired JWT
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Continue to the next security filter
        filterChain.doFilter(request, response);
    }
}
