package authservice.auth;

import authservice.repository.UserRepository;
import authservice.service.UserDetailsServiceImpl;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration  // Marks this class as a Spring configuration class
@EnableMethodSecurity // Enables method-level security annotations like @PreAuthorize
@Data
public class SecurityConfig {

    // Injects a password encoder bean, used for hashing/verifying user passwords
    @Autowired
    private final PasswordEncoder passwordEncoder;

    // Custom service that loads user details from DB and integrates with Spring Security
    @Autowired
    private final UserDetailsServiceImpl userDetailsServiceImpl;


    /**
     * Defines a custom UserDetailsService bean
     * - Takes UserRepository and PasswordEncoder as dependencies
     * - Returns an instance of UserDetailsServiceImpl, which fetches user details (username, roles, etc.)
     */
    @Bean
    @Autowired
    public UserDetailsService userDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return new UserDetailsServiceImpl(userRepository, passwordEncoder);
    }

    /**
     * Defines the main Spring Security filter chain configuration.
     * - Disables CSRF and CORS (stateless API, usually handled elsewhere)
     * - Sets authorization rules for endpoints
     * - Configures stateless session management (JWT based)
     * - Adds our custom JwtAuthFilter BEFORE UsernamePasswordAuthenticationFilter
     * - Registers authentication provider for validating credentials
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {

        return http
                // Disable CSRF since JWT is being used (not sessions/forms)
                .csrf(AbstractHttpConfigurer::disable)

                // Disable CORS (you might want to configure it properly in production instead of disabling)
                .cors(CorsConfigurer::disable)

                // Configure endpoint access rules
                .authorizeHttpRequests(auth -> auth
                        // Allow unauthenticated access to login, signup, and refresh token endpoints
                        .requestMatchers("/auth/v1/login", "/auth/v1/refreshToken", "/auth/v1/signup").permitAll()
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                // Stateless session management (each request validated independently via JWT)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Enable basic auth (not typically used with JWT, but adds extra flexibility)
                .httpBasic(Customizer.withDefaults())

                // Add our JWT filter before the UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

                // Register authentication provider (handles DB lookups + password verification)
                .authenticationProvider(authenticationProvider())

                // Build and return the configured SecurityFilterChain
                .build();
    }

    /**
     * Defines the AuthenticationProvider bean.
     * - Uses DaoAuthenticationProvider (standard Spring Security provider that works with databases)
     * - Configures it with our custom UserDetailsService and password encoder
     * - Responsible for authenticating users when they log in
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsServiceImpl);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        return authenticationProvider;
    }

    /**
     * Defines the AuthenticationManager bean.
     * - Delegates authentication to the configured providers (like DaoAuthenticationProvider)
     * - Used during login to authenticate credentials and return an Authentication object
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}