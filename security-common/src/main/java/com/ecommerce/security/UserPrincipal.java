package com.ecommerce.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetails implementation for Spring Security
 * Holds user information and authorities
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPrincipal implements UserDetails {
    
    private String id;
    private String username;
    private String email;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
    private boolean accountNonExpired = true;
    private boolean accountNonLocked = true;
    private boolean credentialsNonExpired = true;
    private boolean enabled = true;

    /**
     * Factory method to create UserPrincipal from generic User object
     * Expects user object to have id, email, password fields and getRoles() method
     */
    public static UserPrincipal create(Object user) {
        try {
            // Get user properties via reflection
            String id = (String) user.getClass().getMethod("getId").invoke(user);
            String email = (String) user.getClass().getMethod("getEmail").invoke(user);
            String password = (String) user.getClass().getMethod("getPassword").invoke(user);
            
            // Try to get roles, default to empty if not available
            Collection<? extends GrantedAuthority> authorities = Collections.emptyList();
            try {
                Object roles = user.getClass().getMethod("getRoles").invoke(user);
                if (roles instanceof Collection) {
                    authorities = ((Collection<?>) roles).stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toString()))
                            .toList();
                }
            } catch (Exception e) {
                // Roles not available, use empty authorities
            }

            return UserPrincipal.builder()
                    .id(id)
                    .username(email)
                    .email(email)
                    .password(password)
                    .authorities(authorities)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create UserPrincipal", e);
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities != null ? authorities : Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
