package com.careerpilot.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.careerpilot.user.repository.UserRepository;
import com.careerpilot.user.security.JwtAuthenticationFilter;
import com.careerpilot.user.service.JwtService;


@Configuration
@EnableMethodSecurity
public class SecurityConfig {


	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,JwtService jwtService,UserRepository userRepository) throws Exception{

		JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtService,userRepository);

		http
			.csrf(csrf->csrf.disable())
			.sessionManagement(session->
				session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
			)
			.authorizeHttpRequests(auth-> auth
				.requestMatchers(HttpMethod.POST,"/api/users/register").permitAll()
				.requestMatchers(HttpMethod.POST,"/api/users/login").permitAll()
				.anyRequest().authenticated()
			)
			.exceptionHandling(exception ->
			    exception.authenticationEntryPoint(
			        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
			    )
			)
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();

	}

}
