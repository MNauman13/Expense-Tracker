package authservice.controller;

import authservice.entities.RefreshToken;
import authservice.request.AuthRequestDTO;
import authservice.request.RefreshTokenRequestDTO;
import authservice.response.JwtResponseDTO;
import authservice.service.JwtService;
import authservice.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class TokenController
{

    // Spring Security AuthenticationManager is responsible for authenticating user credentials
    @Autowired
    private AuthenticationManager authenticationManager;

    // Service that manages refresh tokens (creation, validation, expiration check)
    @Autowired
    private RefreshTokenService refreshTokenService;

    // Service that handles JWT creation and validation
    @Autowired
    private JwtService jwtService;

    /**
     * Endpoint for authenticating a user and generating tokens.
     * - URL: POST /auth/v1/login
     * - Input: AuthRequestDTO (username & password)
     * - Output: JWT access token + refresh token if authentication succeeds
     */
    @PostMapping("auth/v1/login")
    public ResponseEntity AuthenticateAndGetToken(@RequestBody AuthRequestDTO authRequestDTO){
        // Step 1: Authenticate username and password using Spring Security's AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequestDTO.getUsername(), authRequestDTO.getPassword()));

        // Step 2: If authentication is successful
        if(authentication.isAuthenticated()){
            // Step 2a: Generate a refresh token for this user
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequestDTO.getUsername());

            // Step 2b: Generate a JWT access token for short-term access
            return new ResponseEntity<>(JwtResponseDTO.builder()
                    .accessToken(jwtService.GenerateToken(authRequestDTO.getUsername())) // JWT access token
                    .token(refreshToken.getToken()) // Refresh token
                    .build(), HttpStatus.OK);

        } else {
            // Step 3: If authentication fails, return an error response
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint for refreshing an expired access token using a refresh token.
     * - URL: POST /auth/v1/refreshToken
     * - Input: RefreshTokenRequestDTO (refresh token string)
     * - Output: A new JWT access token + same refresh token
     */
    @PostMapping("auth/v1/refreshToken")
    public JwtResponseDTO refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO){
        return refreshTokenService.findByToken(refreshTokenRequestDTO.getToken()) // Step 1: Look up refresh token in DB
                .map(refreshTokenService::verifyExpiration) // Step 2: Check if refresh token is still valid (not expired)
                .map(RefreshToken::getUserInfo) // Step 3: Get the associated UserInfo (user entity)
                .map(userInfo -> {
                    // Step 4: Generate a new access token for the user
                    String accessToken = jwtService.GenerateToken(userInfo.getUsername());
                    // Step 5: Return new access token with the same refresh token
                    return JwtResponseDTO.builder()
                            .accessToken(accessToken)
                            .token(refreshTokenRequestDTO.getToken()).build();
                }).orElseThrow(() ->
                        // Step 6: If token not found in DB, throw an exception
                        new RuntimeException("Refresh Token is not in DB..!!"));
    }
}

