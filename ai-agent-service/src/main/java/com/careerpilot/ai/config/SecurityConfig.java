package com.careerpilot.ai.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.careerpilot.ai.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception{
    	
    	http
    		.csrf(csrf->csrf.disable())
    		.sessionManagement(session->session
    				.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
    		)
    		.authorizeHttpRequests(auth->auth
    				.requestMatchers("/actuator/health").permitAll()
    				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
    				.requestMatchers("/api/ai/**").authenticated()
                    .anyRequest().authenticated()
    		)
    		.exceptionHandling(exception->exception
    				.authenticationEntryPoint(
    						new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
    				)
    		)
    		.addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );
    	
    	return http.build();
    	
    }
    
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
	
}
