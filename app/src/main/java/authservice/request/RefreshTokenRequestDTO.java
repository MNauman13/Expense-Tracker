package authservice.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   // Lombok: generates getters, setters, equals, hashCode, and toString
@AllArgsConstructor  // Lombok: generates a constructor with all fields
@NoArgsConstructor   // Lombok: generates a no-arg constructor
public class RefreshTokenRequestDTO {
    // --------------------------------------------------------------
    // DTO (Data Transfer Object) Layer
    // --------------------------------------------------------------
    // This class is used to **receive the client’s request payload**
    // when asking for a new access token using a refresh token.
    //
    // Example:
    //   Client sends JSON → { "token": "refresh-token-value" }
    // Spring automatically maps that JSON into this object.

    // The refresh token value sent by the client
    private String token;
}
