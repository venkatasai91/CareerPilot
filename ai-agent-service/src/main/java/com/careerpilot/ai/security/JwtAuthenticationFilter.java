
package com.careerpilot.ai.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.careerpilot.ai.client.UserServiceClient;
import com.careerpilot.ai.dto.UserProfileResponseDto;

import feign.FeignException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserServiceClient userServiceClient;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(
            UserServiceClient userServiceClient,
            ObjectMapper objectMapper) {
        this.userServiceClient = userServiceClient;
        this.objectMapper = objectMapper;
    }


	@Override
	protected void doFilterInternal(
	        HttpServletRequest request,
	        HttpServletResponse response,
	        FilterChain filterChain) throws ServletException, IOException {
	
	    String authorizationHeader = request.getHeader("Authorization");
	
	    if (authorizationHeader == null
	            || !authorizationHeader.startsWith("Bearer ")
	            || authorizationHeader.substring(7).isBlank()) {
	
	        filterChain.doFilter(request, response);
	        return;
	    }
	
	    UserProfileResponseDto user;
	
	    try {
	        user = userServiceClient.getCurrentUser(authorizationHeader);
	
	    } catch (FeignException.Unauthorized
	            | FeignException.Forbidden ex) {
	
	        SecurityContextHolder.clearContext();
	
	        writeErrorResponse(
	                response,
	                HttpStatus.UNAUTHORIZED,
	                "Invalid or expired JWT"
	        );
	        return;
	
	    } catch (FeignException ex) {
	
	        SecurityContextHolder.clearContext();
	
	        writeErrorResponse(
	                response,
	                HttpStatus.SERVICE_UNAVAILABLE,
	                "User Service is currently unavailable"
	        );
	        return;
	    }
	
	    if (user == null || user.getId() == null
	            || user.getEmail() == null
	            || user.getRole() == null
	            || user.getRole().isBlank()) {
	
	        SecurityContextHolder.clearContext();
	
	        writeErrorResponse(
	                response,
	                HttpStatus.UNAUTHORIZED,
	                "Invalid user authentication"
	        );
	        return;
	    }
	
	    AuthenticatedUserPrincipal principal =
	            new AuthenticatedUserPrincipal(
	                    user.getId(),
	                    user.getEmail()
	            );
	
	    UsernamePasswordAuthenticationToken authentication =
	            new UsernamePasswordAuthenticationToken(
	                    principal,
	                    null,
	                    List.of(
	                            new SimpleGrantedAuthority(
	                                    "ROLE_" + user.getRole()
	                            )
	                    )
	            );
	
	    SecurityContextHolder.getContext()
	            .setAuthentication(authentication);
	
	    filterChain.doFilter(request, response);
	}


    private void writeErrorResponse(
            HttpServletResponse response,
            HttpStatus status,
            String message) throws IOException {

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        objectMapper.writeValue(
                response.getOutputStream(),
                java.util.Map.of(
                        "message", message,
                        "status", status.value()
                )
        );
    }
}
