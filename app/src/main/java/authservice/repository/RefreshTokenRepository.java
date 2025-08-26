package authservice.repository;

import authservice.entities.RefreshToken;   // Entity mapped to "tokens" table
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // Marks this interface as a Spring-managed Repository Bean (for DI)
public interface RefreshTokenRepository extends CrudRepository<RefreshToken, Integer> {
    // ---------------------------------------------------------------
    // Repository Layer: Handles CRUD operations for RefreshToken entity
    // ---------------------------------------------------------------
    //
    // CrudRepository<RefreshToken, Integer>
    //   - RefreshToken → the entity this repository manages (mapped to "tokens" table).
    //   - Integer      → the type of the primary key (tokenId in RefreshToken).
    //
    // Spring Data JPA automatically generates the implementation
    // for all CRUD methods (save, findById, delete, etc.).

    // -----------------------------
    // Custom finder method
    // -----------------------------
    //
    // By naming convention, Spring will generate:
    //   findByToken("abc123")
    // → SELECT * FROM tokens WHERE token = 'abc123' LIMIT 1;
    //
    // Return type = Optional<RefreshToken>
    //   - If a matching token exists → Optional contains the entity.
    //   - If not → Optional.empty(), which avoids NullPointerExceptions.
    Optional<RefreshToken> findByToken(String token);
}
