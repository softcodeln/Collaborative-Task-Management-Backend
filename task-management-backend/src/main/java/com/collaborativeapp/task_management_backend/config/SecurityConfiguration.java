package com.collaborativeapp.task_management_backend.config;

import com.collaborativeapp.task_management_backend.security.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain; // Use SecurityFilterChain for Spring Security 6+
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration // Marks this class as a Spring configuration class
@EnableWebSecurity // Enables Spring Security's web security features
public class SecurityConfiguration {

    // Inject AuthenticationConfiguration to get the AuthenticationManager
    // Spring Boot auto-configures AuthenticationConfiguration when spring-boot-starter-security is present
    // And it uses your UserDetailsService and PasswordEncoder beans automatically
    private final AuthenticationConfiguration authenticationConfiguration;
    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfiguration(AuthenticationConfiguration authenticationConfiguration, JwtAuthenticationFilter jwtAuthFilter) {
        this.authenticationConfiguration = authenticationConfiguration;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    // Defines the security filter chain that processes HTTP requests
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                .csrf(csrf -> csrf.disable())// Disable CSRF protection for stateless APIs (common for REST APIs)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Configure session management to stateless
                .authorizeHttpRequests(authorize -> authorize
                        // Permit all requests to public API endpoints (registration, login.)
                        .requestMatchers("/api/auth/**").permitAll()

                        // --- Configure Role-Based Access Rules ---
                        // Example: Only ADMIN role can access user management endpoints
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // Example: Both USER and ADMIN roles can access project endpoints
                        .requestMatchers("/api/projects/**").hasAnyRole("USER", "ADMIN")

                        // Example: Both USER and ADMIN roles can access task endpoints
                        .requestMatchers("/api/tasks/**").hasAnyRole("USER", "ADMIN")

                        //  Require authentication for all other API endpoints
                        .requestMatchers("/api/**").authenticated()
                        // Require authentication for any other request that hasn't been matched
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Return the built security filter chain
        return http.build();
    }

    // --- Password Encoder Bean ---
    // Defines the PasswordEncoder bean that can be injected and used for hashing passwords
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // --- Authentication Manager Bean ---
    // Exposes the AuthenticationManager bean managed by Spring Security
    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    // You would typically add beans for PasswordEncoder, UserDetailsService,
    // AuthenticationManager, etc. here for real user authentication.
    // For now, we are just permitting access to /api/tasks.
}