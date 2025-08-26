package authservice.service;

import authservice.entities.RefreshToken;
import authservice.entities.UserInfo;
import authservice.repository.RefreshTokenRepository;
import authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * RefreshTokenService
 *
 * This service handles all the logic related to Refresh Tokens in the authentication system.
 * A Refresh Token is used to get a new access token (JWT) without forcing the user to log in again,
 * as long as the refresh token itself is still valid (not expired).
 *
 * Responsibilities of this service:
 * - Create a new refresh token for a given user.
 * - Find an existing refresh token in the database.
 * - Check if a refresh token has expired and handle cleanup if it has.
 */
@Service  // Marks this class as a Spring service (business logic layer)
public class RefreshTokenService {

    @Autowired
    RefreshTokenRepository refreshTokenRepository;
    // Spring will automatically inject an implementation of RefreshTokenRepository.
    // Used to save, find, and delete refresh tokens from the database.

    @Autowired
    UserRepository userRepository;
    // Injects the UserRepository to fetch user information when creating refresh tokens.

    /**
     * Creates a new refresh token for a given username.
     *
     * @param username The username for which the refresh token is being generated.
     * @return A newly created RefreshToken object (also saved in the database).
     */
    public RefreshToken createRefreshToken(String username){
        // Find the user from the database using the provided username.
        UserInfo userInfoExtracted = userRepository.findByUsername(username);

        // Build a new refresh token object using the Builder pattern.
        // - token: A random UUID string ensures uniqueness.
        // - expiryDate: Current time + 600,000 ms (10 minutes).
        RefreshToken refreshToken = RefreshToken.builder()
                .userInfo(userInfoExtracted)                  // Link this refresh token to the user
                .token(UUID.randomUUID().toString())          // Generate a random token string
                .expiryDate(Instant.now().plusMillis(600000)) // Token expiry time (10 minutes from now)
                .build();

        // Save the refresh token in the database and return it.
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Finds a refresh token in the database by its token string.
     *
     * @param token The refresh token string.
     * @return An Optional<RefreshToken> (empty if not found).
     */
    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Verifies whether a given refresh token is still valid (not expired).
     * If expired, it deletes the token from the database and throws an error.
     *
     * @param token The refresh token object to verify.
     * @return The same refresh token if it is still valid.
     * @throws RuntimeException if the token is expired.
     */
    public RefreshToken verifyExpiration(RefreshToken token){
        // If the expiry date is before the current time, the token has expired.
        if(token.getExpiryDate().compareTo(Instant.now()) < 0){
            // Delete the expired token from the database (cleanup).
            refreshTokenRepository.delete(token);

            // Throw an exception indicating the token is expired.
            throw new RuntimeException(token.getToken() + " Refresh token is expired. Please make a new login..!");
        }

        // Otherwise, the token is still valid → return it for further use.
        return token;
    }

}

