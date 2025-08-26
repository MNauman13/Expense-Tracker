package authservice.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   // Lombok: generates getters, setters, equals, hashCode, and toString
@AllArgsConstructor  // Lombok: generates constructor with all fields
@NoArgsConstructor   // Lombok: generates a no-arg constructor
@Builder             // Lombok: enables builder pattern for this class
public class AuthRequestDTO {
    // --------------------------------------------------------------
    // DTO (Data Transfer Object) for Authentication Requests
    // --------------------------------------------------------------
    // This class is used to receive **login request payloads**
    // from the client (typically username + password).
    //
    // Example JSON:
    //   { "username": "john_doe", "password": "secret123" }
    //
    // Spring automatically maps that JSON into this object.

    private String username;  // The login identifier (username)
    private String password;  // The raw password provided by the client
}

