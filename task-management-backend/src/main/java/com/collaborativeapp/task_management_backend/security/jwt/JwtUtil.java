package com.collaborativeapp.task_management_backend.security.jwt; // Adjust package if needed

import io.jsonwebtoken.Claims; // Import Claims
import io.jsonwebtoken.Jwts; // Import Jwts
import io.jsonwebtoken.SignatureAlgorithm; // Import SignatureAlgorithm
import io.jsonwebtoken.io.Decoders; // Import Decoders
import io.jsonwebtoken.security.Keys; // Import Keys

import org.springframework.beans.factory.annotation.Value; // Import Value
import org.springframework.security.core.userdetails.UserDetails; // Import UserDetails
import org.springframework.stereotype.Component; // Import Component

import java.security.Key; // Import Key
import java.util.Date; // Import Date
import java.util.HashMap; // Import HashMap
import java.util.Map; // Import Map
import java.util.function.Function; // Import Function

@Component // Marks this as a Spring Component (Bean)
public class JwtUtil {

    // Inject the secret key from application.properties
    @Value("${app.jwt.secret}") // Configure this in application.properties
    private String secret;

    // Inject the expiration time (in milliseconds) from application.properties
    @Value("${app.jwt.expiration-ms}") // Configure this in application.properties
    private long expirationMs;

    // --- Token Generation ---

    // Generates a JWT for a given UserDetails
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>(); // Add claims if needed (e.g., user roles)
        // claims.put("roles", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));
        return createToken(claims, userDetails.getUsername());
    }

    // Creates the JWT token
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)                      // Set claims
                .setSubject(subject)                    // Set subject (usually username)
                .setIssuedAt(new Date(System.currentTimeMillis())) // Set issue date
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs)) // Set expiration date
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Sign the token with the secret key and algorithm
                .compact();                             // Build and compact the token
    }

    // Gets the signing key from the base64 encoded secret string
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret); // Decode the base64 secret
        return Keys.hmacShaKeyFor(keyBytes); // Create HMAC SHA key
    }

    // --- Token Validation and Extraction ---

    // Extracts the username (subject) from the token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extracts the expiration date from the token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Extracts a specific claim from the token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extracts all claims from the token
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // Use the same signing key for parsing
                .build()
                .parseClaimsJws(token) // Parse and validate the token's signature
                .getBody();             // Get the claims body
    }

    // Checks if the token is expired
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Validates the token against UserDetails
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token)); // Check username and expiration
    }
}