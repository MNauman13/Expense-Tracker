package authservice.service;

import authservice.entities.UserInfo;
import authservice.entities.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CustomUserDetails extends UserInfo implements UserDetails {
    // -------------------------------------------------------------------
    // Custom implementation of Spring Security's UserDetails interface.
    //
    // Purpose:
    //   - Bridges your application's UserInfo entity with Spring Security.
    //   - Adapts UserInfo into the standard UserDetails object that Spring
    //     Security uses internally for authentication and authorization.
    // -------------------------------------------------------------------

    private String username;   // holds username from UserInfo entity
    private String password;   // holds password (already hashed in DB)
    Collection<? extends GrantedAuthority> authorities; // holds granted roles

    // Constructor → adapts UserInfo into a Spring Security UserDetails
    public CustomUserDetails(UserInfo byUsername) {
        // Map basic fields
        this.username = byUsername.getUsername();
        this.password = byUsername.getPassword();

        // Map roles into GrantedAuthorities
        List<GrantedAuthority> auths = new ArrayList<>();
        for(UserRole role : byUsername.getRoles()){
            // Convert each role into a Spring Security authority
            // Example: "ADMIN" → new SimpleGrantedAuthority("ADMIN")
            auths.add(new SimpleGrantedAuthority(role.getName().toUpperCase()));
        }
        this.authorities = auths;
    }

    // -------------------------------------------------------------------
    // Implementation of UserDetails interface methods
    // Spring Security requires these to understand user state & privileges
    // -------------------------------------------------------------------

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    // For simplicity, all checks return true (account always valid)
    // In a real-world app, these could be mapped to DB flags
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}

