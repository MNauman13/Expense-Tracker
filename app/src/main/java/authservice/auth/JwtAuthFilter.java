package authservice.auth;

import authservice.service.JwtService;
import authservice.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthFilter is a custom security filter that intercepts every HTTP request
 * (thanks to OncePerRequestFilter) and checks if a valid JWT is provided.
 * If the token is valid → authenticate the user and set SecurityContext.
 * If not → request proceeds without authentication (Spring Security handles denial later).
 */
@Component
@AllArgsConstructor
@Data
public class JwtAuthFilter extends OncePerRequestFilter
{
    // Service for extracting username and validating JWT tokens
    @Autowired
    private final JwtService jwtService;

    // Custom service to load user details from DB (implements UserDetailsService)
    @Autowired
    private final UserDetailsServiceImpl userDetailsService;


    /**
     * Core filtering logic:
     * - Extract JWT token from Authorization header
     * - Validate token
     * - If valid, authenticate user by setting SecurityContext
     * - If not, let request pass through as unauthenticated
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException, ServletException
    {
        // 1. Extract the "Authorization" header from the incoming request
        String authHeader = request.getHeader("Authorization");

        String token = null;
        String username = null;

        // 2. Check if the header exists AND starts with "Bearer "
        // Example: "Authorization: Bearer <JWT_TOKEN>"
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            // Extract actual JWT token (remove "Bearer " prefix)
            token = authHeader.substring(7);

            // Use JwtService to extract username (subject) from token
            username = jwtService.extractUsername(token);
        }

        /**
         * 3. Authentication check:
         * - Ensure username was successfully extracted
         * - Ensure SecurityContext is not already authenticated (avoid overwriting)
         */
        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
            // Load user details (roles, password, etc.) from DB using our service
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 4. Validate token using JwtService
            if(jwtService.validateToken(token, userDetails)){
                // If token is valid → create authentication object
                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,                // Principal (user identity)
                                null,                       // No credentials needed (already authenticated by JWT)
                                userDetails.getAuthorities() // Roles/permissions
                        );

                // Attach request details (IP, session, etc.) for context
                authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in SecurityContext → user is now authenticated
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        // 5. Continue the filter chain (either authenticated or not)
        filterChain.doFilter(request, response);
    }
}

