package authservice.service;

import authservice.entities.UserInfo;
import authservice.eventProducer.UserInfoProducer;
import authservice.model.UserInfoDto;
import authservice.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

/**
 * UserDetailsServiceImpl integrates the application's user management system
 * with Spring Security's authentication framework.
 *
 * Responsibilities:
 * 1. Loads user details (username, password, roles) when authentication occurs.
 * 2. Provides signup functionality for new users.
 * 3. Ensures passwords are securely encoded before saving.
 *
 * This class is marked as a Spring @Component, so it's automatically detected
 * and managed by Spring's dependency injection system.
 */
@Component
@AllArgsConstructor
@Data
public class UserDetailsServiceImpl implements UserDetailsService {

    /**
     * Repository for accessing and storing UserInfo entities in the database.
     */
    @Autowired
    private final UserRepository userRepository;

    /**
     * Password encoder used to hash passwords before persisting them.
     * This ensures passwords are never stored in plain text.
     */
    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final UserInfoProducer userInfoProducer;

    /**
     * Logger to track important events and errors for debugging and monitoring.
     */
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    /**
     * Loads a user by their username. This method is automatically called by
     * Spring Security during authentication.
     *
     * @param username the username of the user attempting to log in
     * @return a UserDetails object containing user credentials and authorities
     * @throws UsernameNotFoundException if no user with the given username exists
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.debug("Entering loadUserByUsername method...");

        // Query the database for a user with the given username
        UserInfo user = userRepository.findByUsername(username);

        // If no user is found, throw an exception recognized by Spring Security
        if (user == null) {
            log.error("Username not found: " + username);
            throw new UsernameNotFoundException("User could not be found!");
        }

        log.info("User authenticated successfully: " + username);

        // Wrap UserInfo inside CustomUserDetails, which implements UserDetails
        return new CustomUserDetails(user);
    }

    /**
     * Checks if a user already exists in the system.
     *
     * @param userInfoDto DTO containing username and password (from signup request)
     * @return the UserInfo if it exists, otherwise null
     */
    public UserInfo checkIfUserAlreadyExist(UserInfoDto userInfoDto) {
        return userRepository.findByUsername(userInfoDto.getUsername());
    }

    /**
     * Handles the signup process for new users.
     * Steps:
     * 1. Encode the password using PasswordEncoder.
     * 2. Check if the username is already taken.
     * 3. If not taken, generate a new unique userId and save the user to the database.
     *
     * @param userInfoDto DTO containing user signup information
     * @return true if signup is successful, false if user already exists
     */
    public Boolean signupUser(UserInfoDto userInfoDto) {

        // Encode password before saving to ensure security
        userInfoDto.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));

        // Prevent duplicate usernames
        if (Objects.nonNull(checkIfUserAlreadyExist(userInfoDto))) {
            return false;
        }

        // Generate a unique ID for the new user
        String userId = UUID.randomUUID().toString();

        // Create and save new UserInfo entity (roles initially empty HashSet)
        userRepository.save(
                new UserInfo(userId, userInfoDto.getUsername(), userInfoDto.getPassword(), new HashSet<>())
        );

        userInfoProducer.sendEventToKafka(userInfoDto);
        return true;
    }
}

/* ===================== FILE SUMMARY =====================
 * This class is the bridge between Spring Security and the
 * application's user database.
 *
 * - loadUserByUsername: Required by Spring Security for authentication.
 * - checkIfUserAlreadyExist: Prevents duplicate signups.
 * - signupUser: Handles new user registration with secure password storage.
 *
 * In short, it ensures users can securely sign up and log in,
 * while providing Spring Security the user details it needs.
 * ======================================================= */

