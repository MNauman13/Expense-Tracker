package authservice.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   // Lombok: generates getters, setters, equals, hashCode, and toString
@AllArgsConstructor  // Lombok: generates constructor with all fields
@NoArgsConstructor   // Lombok: generates no-arg constructor
@Builder             // Lombok: enables builder pattern
public class JwtResponseDTO {
    // --------------------------------------------------------------
    // DTO (Data Transfer Object) for JWT Authentication Response
    // --------------------------------------------------------------
    // This class is sent **from the server to the client**
    // after a successful login/authentication.
    //
    // It contains the generated JWT tokens (access + refresh).
    // The client will store them (e.g. in memory, cookies, or local storage)
    // and send the access token with every authenticated request.
    //
    // Example JSON Response:
    //   {
    //     "accessToken": "eyJhbGciOiJIUzI1...",
    //     "token": "f8b3a7d4-1234-45ab-9c99-..."
    //   }
    //
    // - accessToken → Short-lived JWT used for authorization
    // - token       → Refresh token (used to request new access tokens)
    //
    // --------------------------------------------------------------

    private String accessToken;  // Short-lived JWT for API authentication
    private String token;        // Long-lived refresh token (maps to DB entry)
}

