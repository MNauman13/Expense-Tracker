package authservice.repository;

import authservice.entities.UserInfo;        // Entity mapped to "users" table
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // Marks this as a Spring Data Repository (makes it a Spring Bean for DI)
public interface UserRepository extends CrudRepository<UserInfo, Long> {
    // ---------------------------------------------------------------
    // Repository Layer: Provides CRUD operations for UserInfo entity
    // ---------------------------------------------------------------
    //
    // Extends CrudRepository<UserInfo, Long>
    //   - UserInfo → the entity this repository manages (mapped to "users" table).
    //   - Long → the type of the primary key.
    //            ⚠ Note: In your UserInfo entity, the @Id field is actually a String,
    //            but here it's declared as Long → mismatch.
    //            This should normally match (CrudRepository<UserInfo, String>).
    // ---------------------------------------------------------------

    // -----------------------------
    // Custom finder method
    // -----------------------------
    //
    // Spring Data automatically derives a query from this method name:
    //   findByUsername("john")
    // → SELECT * FROM users WHERE username = 'john' LIMIT 1;
    //
    // Return type is `UserInfo` (not Optional),
    // so if the user isn’t found, this can return null.
    UserInfo findByUsername(String username);
}

