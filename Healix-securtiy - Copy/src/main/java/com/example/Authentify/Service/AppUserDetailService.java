package com.example.Authentify.Service;

import com.example.Authentify.Model.User; // Assuming you have a User entity
import com.example.Authentify.Repo.Repo;
import com.example.Authentify.Repo.Repo; // Assuming you have a UserRepository
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppUserDetailService implements UserDetailsService {

    private final Repo userRepository; // Inject your user repository

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found with email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });

        log.debug("User found: {}, Role: {}, Enabled: {}", user.getEmail(), user.getRole(), user.getIsAccountVerified());

        // Create UserDetails with proper ROLE_ prefix
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword()) // Should be BCrypt encoded
                .authorities(getAuthorities(user.getRole().toString())) // Add ROLE_ prefix here
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.getIsAccountVerified()) // Enable only if account is verified
                .build();
    }

    private Collection<? extends GrantedAuthority> getAuthorities(String role) {
        // Add ROLE_ prefix if not already present
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        log.debug("Creating authority: {}", roleWithPrefix);
        return Collections.singleton(new SimpleGrantedAuthority(roleWithPrefix));
    }
}