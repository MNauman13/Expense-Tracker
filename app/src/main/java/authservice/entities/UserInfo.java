package authservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents the "users" table in the database.
 * This entity stores basic user information such as ID, username,
 * password, and associated roles.
 */
@Entity
@Data // Lombok: generates getters, setters, equals, hashCode, and toString automatically
@ToString
@NoArgsConstructor // Lombok: generates a no-args constructor
@AllArgsConstructor // Lombok: generates a constructor with all fields
@Table(name = "users") // Explicitly maps this entity to the "users" table
public class UserInfo {

    /**
     * Primary key for the "users" table.
     * Mapped to the column "user_id".
     * Each user has a unique identifier.
     */
    @Id
    @Column(name = "user_id")
    private String userId;

    /**
     * Username field for login and identification.
     * Ideally should be unique in the system.
     */
    private String username;

    /**
     * Password field for authentication.
     * In a real-world application, this should always be
     * stored in a hashed & salted format, never plain text.
     */
    private String password;

    /**
     * Relationship: Many-to-Many between users and roles.
     * - A single user can have multiple roles (e.g., ADMIN, USER).
     * - A role can be assigned to multiple users.
     *
     * This is implemented using a join table "users_roles".
     * - "user_id" column links to this entity (UserInfo).
     * - "role_id" column links to the UserRole entity.
     *
     * FetchType.EAGER ensures roles are always loaded
     * whenever a UserInfo object is fetched.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles", // Join table name
            joinColumns = @JoinColumn(name = "user_id"), // Foreign key referencing "users.user_id"
            inverseJoinColumns = @JoinColumn(name = "role_id") // Foreign key referencing "roles.role_id"
    )
    private Set<UserRole> roles = new HashSet<>();
}


