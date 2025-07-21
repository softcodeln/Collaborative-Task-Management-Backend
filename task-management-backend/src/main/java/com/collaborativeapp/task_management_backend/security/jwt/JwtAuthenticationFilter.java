package com.collaborativeapp.task_management_backend.security.jwt; // Adjust package if needed

import jakarta.servlet.FilterChain; // Import FilterChain
import jakarta.servlet.ServletException; // Import ServletException
import jakarta.servlet.http.HttpServletRequest; // Import HttpServletRequest
import jakarta.servlet.http.HttpServletResponse; // Import HttpServletResponse

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Import UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder; // Import SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails; // Import UserDetails
import org.springframework.security.core.userdetails.UserDetailsService; // Import UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Import WebAuthenticationDetailsSource
import org.springframework.stereotype.Component; // Import Component
import org.springframework.web.filter.OncePerRequestFilter; // Import OncePerRequestFilter

import java.io.IOException; // Import IOException

@Component // Marks this as a Spring Component (Bean)
// Extends OncePerRequestFilter to ensure filter runs once per request
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService; // Inject UserDetailsService (your CustomUserDetailsService)

    @Autowired
    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService; // Initialize UserDetailsService
    }

    // This method contains the filter logic
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Get the Authorization header from the request
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 2. Check if the header exists and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // If not, pass the request to the next filter in the chain and stop
            filterChain.doFilter(request, response);
            return; // Exit the method
        }

        // 3. Extract the JWT token (remove "Bearer " prefix)
        jwt = authHeader.substring(7);

        // 4. Extract the username from the JWT token
        // Handle potential errors during token extraction/parsing
        try {
            username = jwtUtil.extractUsername(jwt);
        } catch (Exception e) {
            // Log error or handle invalid token format
            // For now, just pass the request along, authentication will fail later
            System.err.println("Error extracting username from JWT: " + e.getMessage()); // Simple logging
            filterChain.doFilter(request, response);
            return;
        }


        // 5. If username is extracted and there is no existing authentication in the SecurityContextHolder
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 6. Load UserDetails for the extracted username using the UserDetailsService
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 7. Validate the token against the loaded UserDetails
            // Also implicitly validates the token signature inside jwtUtil.extractAllClaims
            if (jwtUtil.validateToken(jwt, userDetails)) {

                // 8. If the token is valid, create an Authentication object
                // This object represents the authenticated user for this request
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,          // The authenticated user principal (UserDetails)
                        null,                 // Credentials (null for token-based auth after verification)
                        userDetails.getAuthorities() // User's authorities/roles
                );

                // 9. Set additional details about the authentication request (optional but good practice)
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 10. Set the Authentication object in the SecurityContextHolder
                // This tells Spring Security that the current request is authenticated
                SecurityContextHolder.getContext().setAuthentication(authToken);

                // Log success (optional)
                // System.out.println("User authenticated successfully: " + username);
            }
        }

        // 11. Continue the filter chain
        filterChain.doFilter(request, response);
    }
}