package com.budget.application.security;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.budget.application.models.User;
import com.budget.application.repositories.UserRepository;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final JwtFilter jwtAuthFilter;
	private final UserRepository userRepository;

	// Constructor with exact parameter spellings
	public SecurityConfig(JwtFilter jwtAuthFilter, UserRepository userRepository) {
		this.jwtAuthFilter = jwtAuthFilter;
		this.userRepository = userRepository;
	}

	/*
	 * @Bean public UserDetailsService userDetailsService() {
	 * userRepository.findByUsername(null)
	 * 
	 * return username -> userRepository.findByUsername(username) .orElseThrow(() ->
	 * new UsernameNotFoundException("User not found: " + username)); }
	 */
	@Bean
	public UserDetailsService userDetailsService() {
		return new UserDetailsService() {
			@Override
			public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
				// 1. Execute database lookup
				Optional<User> userOptional = userRepository.findByUsername(username);

				// 2. Evaluate boundary tracking conditions
				if (userOptional.isPresent()) {
					return userOptional.get();
				} else {
					throw new UsernameNotFoundException("User not found: " + username);
				}
			}
		};
	}
	
	

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/*
	 * @Bean public AuthenticationProvider authenticationProvider(
	 * UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
	 * 
	 * DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
	 * authProvider.setUserDetailsService(userDetailsService);
	 * authProvider.setPasswordEncoder(passwordEncoder); return authProvider; }
	 */

	@Bean
	public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder) {

		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
		/*
		 * authProvider.setUserDetailsService(userDetailsService.);
		 * authProvider.setPasswordEncoder(passwordEncoder);
		 */

		// FIX: Force Spring Security to stop hiding the UsernameNotFoundException
		authProvider.setHideUserNotFoundExceptions(false);

		return authProvider;
	}

	/*
	 * @Bean public AuthenticationManager
	 * authenticationManager(AuthenticationConfiguration config) throws Exception {
	 * return config.getAuthenticationManager(); }
	 */
	 @Bean
	    public AuthenticationManager authenticationManager(
	            HttpSecurity http, 
	            UserDetailsService userDetailsService, 
	            PasswordEncoder passwordEncoder) throws Exception {
	        
	        AuthenticationManagerBuilder authenticationManagerBuilder = 
	                http.getSharedObject(AuthenticationManagerBuilder.class);
	        
	        // FIX: Explicitly tie your password encoder and user detail definitions together
	        authenticationManagerBuilder
	                .userDetailsService(userDetailsService)
	                .passwordEncoder(passwordEncoder);
	                
	        return authenticationManagerBuilder.build();
	    }

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider)
			throws Exception {
		http.csrf(csrf -> csrf.disable()).headers(headers -> headers.frameOptions(frame -> frame.disable())) // Enable
																												// H2
																												// web
																												// console
				.authorizeHttpRequests(auth -> auth.requestMatchers("/api/budget/home").permitAll()
						.requestMatchers("/api/budget/auth/**").permitAll().requestMatchers("/h2-console/**")
						.permitAll().anyRequest().authenticated())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authenticationProvider(authenticationProvider)
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
					response.setContentType("application/json");
					response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
					response.getWriter().write(
							"{\"error\": \"Unauthorized\", \"message\": \"" + authException.getMessage() + "\"}");
				}));

		return http.build();
	}

}
