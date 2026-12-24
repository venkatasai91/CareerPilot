package com.careerpilot.user.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.careerpilot.user.entity.User;
import com.careerpilot.user.repository.UserRepository;
import com.careerpilot.user.service.JwtService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UserRepository userRepository;

	public JwtAuthenticationFilter(
	        JwtService jwtService,
	        UserRepository userRepository) {

	    this.jwtService = jwtService;
	    this.userRepository = userRepository;
	}

	@Override
	public void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain filterChain) throws ServletException,IOException{

		String authHeader=request.getHeader("Authorization");

		if(authHeader==null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}
		try {

			String token=authHeader.substring(7);

			String email=jwtService.extractEmail(token);

			if(jwtService.validateToken(token, email) && SecurityContextHolder.getContext().getAuthentication()==null ) {

				User user = userRepository.findByEmail(email).orElse(null);

				if (user != null && user.isEnabled()) {

				    SimpleGrantedAuthority authority =
				            new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

				    UsernamePasswordAuthenticationToken authentication =
				            new UsernamePasswordAuthenticationToken(
				                    email,
				                    null,
				                    List.of(authority)
				            );

				    authentication.setDetails(
				            new WebAuthenticationDetailsSource().buildDetails(request)
				    );

				    SecurityContextHolder.getContext().setAuthentication(authentication);
				}

			}
		}
		catch (JwtException | IllegalArgumentException exception) {

            SecurityContextHolder.clearContext();
        }
		filterChain.doFilter(request, response);

	}

}
