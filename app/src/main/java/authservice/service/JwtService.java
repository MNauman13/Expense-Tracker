package authservice.service;

// JWT library imports from io.jsonwebtoken (JJWT library).
// These provide classes to create, parse, and validate JWT tokens.
import io.jsonwebtoken.Claims;                // Represents the payload inside a JWT (the "claims").
import io.jsonwebtoken.Jwts;                  // Entry point to build/parse JWTs.
import io.jsonwebtoken.SignatureAlgorithm;    // Enum of supported signing algorithms (e.g., HS256).
import io.jsonwebtoken.io.Decoders;           // Utility to decode base64 strings.
import io.jsonwebtoken.security.Keys;         // Utility to create cryptographic keys for signing tokens.

import org.springframework.security.core.userdetails.UserDetails;
// `UserDetails` represents the authenticated user in Spring Security.

import org.springframework.stereotype.Service;
// Marks this class as a Spring-managed Service (so it can be injected into other classes).

import java.security.Key;                     // Represents a cryptographic signing key.
import java.util.Date;                        // Used for issued-at and expiration timestamps.
import java.util.HashMap;                     // For storing claims inside a JWT.
import java.util.Map;                         // Generic map for claims.
import java.util.function.Function;           // Functional interface, used here to extract claims flexibly.

/**
 * JwtService
 * ----------
 * This service is responsible for:
 *  - Creating JWT tokens when a user logs in.
 *  - Extracting information (claims) from tokens (like username, expiration).
 *  - Validating tokens (checking if correct user and not expired).
 *
 * It acts as the "JWT manager" in the authentication system.
 */
@Service
public class JwtService {

    // A secret key (base64 encoded) used to sign and verify JWT tokens.
    // This must be kept safe (like an environment variable in production).
    public static final String SECRET = "357638792F423F4428472B4B6250655368566D597133743677397A2443264629";

    /**
     * Extracts the username (subject) from a JWT token.
     * @param token the JWT token.
     * @return username stored in the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the expiration date of the JWT token.
     * @param token the JWT token.
     * @return expiration date.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic method to extract any claim using a claims resolver function.
     * Example: extractClaim(token, Claims::getSubject) → username
     *
     * @param token the JWT token.
     * @param claimsResolver function defining which claim to extract.
     * @param <T> type of the claim (String, Date, etc.).
     * @return extracted claim.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extracts all claims (payload) from the JWT by verifying it with the signing key.
     * @param token the JWT token.
     * @return Claims object containing all data inside the token.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()                       // Start building a JWT parser
                .setSigningKey(getSignKey())    // Set signing key to verify authenticity
                .build()                        // Build parser
                .parseClaimsJws(token)          // Parse the signed JWT
                .getBody();                     // Extract the claims (payload)
    }

    /**
     * Checks if the JWT is expired by comparing its expiration date with the current time.
     * @param token the JWT token.
     * @return true if expired, false otherwise.
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validates a JWT token:
     *  - Username in token must match the userDetails username.
     *  - Token must not be expired.
     *
     * @param token the JWT token.
     * @param userDetails the user object loaded by Spring Security.
     * @return true if token is valid, false otherwise.
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Generates a JWT token for a given username.
     * This will be used when a user successfully logs in.
     *
     * @param username the user's username.
     * @return a signed JWT token.
     */
    public String GenerateToken(String username){
        Map<String, Object> claims = new HashMap<>(); // Extra data can be added here.
        return createToken(claims, username);
    }

    /**
     * Helper method that creates a JWT with:
     *  - Claims (extra data, empty here).
     *  - Subject (username).
     *  - IssuedAt (current timestamp).
     *  - Expiration (current + 1 minute in this case).
     *  - Signed with the secret key using HS256 algorithm.
     *
     * @param claims extra data to include in the token.
     * @param username subject (the owner of the token).
     * @return signed JWT as a compact string.
     */
    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*1)) // 1 minute validity
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Converts the secret string into a cryptographic signing key.
     * Uses Base64 decoding and HMAC SHA algorithm.
     *
     * @return Key object for signing and verifying JWTs.
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);  // Decode base64 secret into bytes
        return Keys.hmacShaKeyFor(keyBytes);              // Generate HMAC-SHA key
    }
}

/**
 * ========================
 * FILE SUMMARY (JwtService)
 * ========================
 * - Acts as the JWT manager in the auth flow.
 * - Responsible for:
 *    1. Generating JWTs when a user logs in (GenerateToken).
 *    2. Extracting claims like username and expiration.
 *    3. Validating tokens to ensure authenticity and expiry.
 *
 * - Integration in auth flow:
 *    - User logs in → JwtService.GenerateToken() creates token.
 *    - Subsequent requests → Token is passed in headers.
 *    - JwtService.validateToken() confirms if token is valid.
 *
 * Without this service, the application cannot securely generate
 * or validate user authentication tokens.
 */

