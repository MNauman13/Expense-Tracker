package authservice.controller;

import authservice.entities.RefreshToken;
import authservice.model.UserInfoDto;
import authservice.response.JwtResponseDTO;
import authservice.service.JwtService;
import authservice.service.RefreshTokenService;
import authservice.service.UserDetailsServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * AuthController handles authentication-related endpoints such as signup, login, and token management.
 *
 * - @RestController: Marks this class as a Spring REST controller where methods return JSON/XML responses.
 * - @AllArgsConstructor: Lombok annotation that generates a constructor with all required fields.
 * - This controller interacts with JwtService, RefreshTokenService, and UserDetailsServiceImpl to handle user signup
 *   and issue JWT + Refresh Tokens for sessionless authentication.
 */
@AllArgsConstructor
@RestController
public class AuthController
{
    // Service responsible for creating, validating, and extracting info from JWT tokens
    @Autowired
    private JwtService jwtService;

    // Service responsible for creating and validating refresh tokens
    @Autowired
    private RefreshTokenService refreshTokenService;

    // Custom implementation of UserDetailsService for handling user signup and fetching user details
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Endpoint for signing up a new user.
     * URL: POST /auth/v1/signup
     *
     * @param userInfoDto DTO containing user registration info (username, password, roles, etc.)
     * @return ResponseEntity with either:
     *         - A successful response including access token and refresh token if signup succeeds
     *         - An error response if the user already exists or if an exception occurs
     */
    @PostMapping("auth/v1/signup")
    public ResponseEntity SignUp(@RequestBody UserInfoDto userInfoDto){
        try{
            // Attempt to sign up the user using the provided DTO
            Boolean isSignUped = userDetailsService.signupUser(userInfoDto);

            // If signupUser returned false → user already exists
            if(Boolean.FALSE.equals(isSignUped)){
                return new ResponseEntity<>("Already Exist", HttpStatus.BAD_REQUEST);
            }

            // If user is newly signed up → generate a refresh token linked to the username
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDto.getUsername());

            // Generate a JWT access token for immediate use (short-lived)
            String jwtToken = jwtService.GenerateToken(userInfoDto.getUsername());

            // Respond with both access token and refresh token wrapped in JwtResponseDTO
            return new ResponseEntity<>(JwtResponseDTO.builder()
                    .accessToken(jwtToken)
                    .token(refreshToken.getToken())
                    .build(), HttpStatus.OK);
        }
        catch (Exception ex){
            // If something unexpected goes wrong → return Internal Server Error response
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
