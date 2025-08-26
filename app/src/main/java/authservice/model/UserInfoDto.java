package authservice.model;

import authservice.entities.UserInfo;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

// =============================
// UserInfoDto (Data Transfer Object)
// =============================
//
// Purpose:
// --------
// - A DTO is used to carry data between processes or layers of the application.
// - Unlike the JPA `UserInfo` entity, this class is not directly tied to the database schema.
// - This DTO extends `UserInfo`, meaning it inherits all fields from the entity and
//   can add extra ones specific to API interactions or external representation.
//
// Jackson Annotations:
// --------------------
// @JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
// - Ensures that when this object is serialized to JSON, all field names
//   are automatically converted to `snake_case` (e.g., "lastName" → "last_name").
// - This is especially useful for APIs that need snake_case formatting
//   while keeping Java field names in camelCase.
//
// Example:
// --------
// Java field:    lastName
// JSON output:   { "last_name": "Smith" }
//
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInfoDto extends UserInfo {

    // -----------------------------
    // Additional Fields
    // -----------------------------

    // The username for login purposes (might override or extend `UserInfo`’s username).
    private String username;

    // User's last name (extra detail not necessarily in the core `UserInfo` entity).
    private String lastName;

    // User's phone number (represented as Long for numeric storage).
    private Long phoneNumber;

    // User's email address (commonly required for account recovery, login, or notifications).
    private String email;

    // -----------------------------
    // Grand Summary
    // -----------------------------
    // - This class inherits all fields from `UserInfo` AND adds more user-related attributes.
    // - Used mainly for communication with clients (API input/output) rather than DB persistence.
    // - Keeps API contracts clean and separate from the database design.
    // - JSON serialization will follow snake_case conventions automatically.
}

