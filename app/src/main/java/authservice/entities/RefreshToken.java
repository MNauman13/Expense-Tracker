package authservice.entities;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Table(name = "tokens")
public class RefreshToken {
    // -------------------------------------------------------------------
    // Represents a "refresh token" in the database.
    //
    // Purpose:
    //   - Stores long-lived tokens that allow clients to request new
    //     access tokens without re-entering credentials.
    //   - Typically complements short-lived JWT access tokens.
    //
    // Key Features:
    //   - Linked 1-to-1 with a user (UserInfo entity).
    //   - Has expiry date, after which the token is invalid.
    //   - Persisted in "tokens" table in DB.
    // -------------------------------------------------------------------

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;   // Primary key (auto-increment ID for token record)

    private String token;  // The actual refresh token string (random, secure)

    private Instant expiryDate;  // Expiration timestamp → after this, unusable

    // -------------------------------------------------------------------
    // Relationship with UserInfo:
    //   - One user has one refresh token (1-to-1 mapping).
    //   - The "tokens" table will store a foreign key pointing to user_id.
    //   - JoinColumn enforces DB relationship.
    // -------------------------------------------------------------------
    @OneToOne
    @JoinColumn(name = "id", referencedColumnName = "user_id")
    private UserInfo userInfo;
}


