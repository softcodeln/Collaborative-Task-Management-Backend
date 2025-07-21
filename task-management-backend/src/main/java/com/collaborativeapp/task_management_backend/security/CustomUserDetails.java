package com.collaborativeapp.task_management_backend.security; // Adjust package if needed

import com.collaborativeapp.task_management_backend.model.User; // Import your User entity
import org.springframework.security.core.GrantedAuthority; // Import GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails; // Import UserDetails

import java.util.Collection;
import java.util.Collections; // Import Collections

// This class adapts your User entity to Spring Security's UserDetails interface
public class CustomUserDetails implements UserDetails {

    private final User user; // Holds a reference to your User entity

    public CustomUserDetails(User user) {
        this.user = user;
    }

    // --- Implementation of UserDetails methods ---

    // Returns the authorities granted to the user (e.g., roles)
    // For now, we'll return an empty collection or a default role later
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = user.getRole();

        GrantedAuthority authority = new SimpleGrantedAuthority(role);

        return Collections.singletonList(authority);
    }

    // Returns the password used to authenticate the user (the HASHED password)
    @Override
    public String getPassword() {
        return user.getPassword(); // Return the hashed password from your User entity
    }

    // Returns the username used to authenticate the user
    @Override
    public String getUsername() {
        return user.getUsername(); // Return the username from your User entity
    }

    // Indicates whether the user's account has expired. (True means valid)
    @Override
    public boolean isAccountNonExpired() {
        return true; // For simplicity, assume accounts don't expire
    }

    // Indicates whether the user is locked or unlocked. (True means not locked)
    @Override
    public boolean isAccountNonLocked() {
        return true; // For simplicity, assume accounts are not locked
    }

    // Indicates whether the user's credentials (password) has expired. (True means valid)
    @Override
    public boolean isCredentialsNonExpired() {
        return true; // For simplicity, assume credentials don't expire
    }

    // Indicates whether the user is enabled or disabled. (True means enabled)
    @Override
    public boolean isEnabled() {
        return true; // For simplicity, assume users are enabled
    }

    // --- Optional: Provide access to the underlying User entity ---
    public User getUser() {
        return user;
    }
}