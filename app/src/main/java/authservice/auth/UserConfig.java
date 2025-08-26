// =============================================
// package: authservice.auth
// File: UserConfig.java
// =============================================
// GRAND SUMMARY:
// Simple configuration class providing a PasswordEncoder bean used across the app
// (e.g., for hashing passwords on signup and for DAO authentication checks).

package authservice.auth;

import org.springframework.context.annotation.Bean;        // Allows us to expose a bean from a @Configuration
import org.springframework.context.annotation.Configuration; // Marks this class as a source of bean definitions
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Concrete encoder
import org.springframework.security.crypto.password.PasswordEncoder;     // Contract used by Spring Security

@Configuration                         // Marks this as a configuration class
public class UserConfig                 // Class name (no special semantics)
{

    @Bean                              // Exposes the method return as a bean in the context
    public PasswordEncoder passwordEncoder() {
        // BCrypt is a strong one-way hashing function; never store raw passwords.
        return new BCryptPasswordEncoder();
    }
}
// WRAP‑UP: Any class needing a PasswordEncoder can @Autowired it. BCrypt is the standard secure default.
