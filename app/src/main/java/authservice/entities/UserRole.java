package authservice.entities;

import jakarta.persistence.*;  // JPA annotations for database mapping
import lombok.*;              // Lombok generates boilerplate code (getters, setters, etc.)

// =============================
// UserRole Entity
// =============================
// This class represents a "Role" that can be assigned to one or more users.
// Examples of roles: "ADMIN", "USER", "MANAGER", etc.
// In security-based applications, roles are used to define permissions
// (what actions a user is allowed to perform).
//
// This entity is mapped to a database table named "roles".
@Entity
@Data                    // Lombok: generates getters, setters, equals, hashCode, and toString automatically
@ToString                // Lombok: generates a readable toString() (redundant here since @Data includes it, but harmless)
@NoArgsConstructor       // Lombok: generates a no-argument constructor (needed by JPA)
@AllArgsConstructor      // Lombok: generates a constructor with all fields (useful for testing or manual object creation)
@Table(name = "roles")   // Explicitly tells JPA this entity maps to the "roles" table
public class UserRole {

    // -----------------------------
    // Fields
    // -----------------------------

    @Id   // Marks this as the primary key column
    @GeneratedValue(strategy = GenerationType.AUTO)
    // The database will auto-generate the ID when a new row is inserted.
    // Strategy.AUTO lets the JPA provider (e.g., Hibernate) pick the best generation type
    // depending on the underlying database (commonly an auto-increment column).
    @Column(name = "role_id")  // Explicitly names the column in the "roles" table as "role_id"
    private Long roleId;

    // The human-readable name of the role (e.g., "ADMIN", "USER").
    // Typically used in authorization checks like:
    // if (user.getRoles().contains("ADMIN")) { ... }
    private String name;

    // -----------------------------
    // Grand Summary
    // -----------------------------
    // This class represents the "role" concept in your security model.
    // It works together with the `UserInfo` entity (which has a many-to-many relationship with roles).
    // Each user can have multiple roles, and each role can belong to multiple users.
    //
    // Example:
    // - User Alice -> Roles: [ADMIN, USER]
    // - User Bob   -> Roles: [USER]
    //
    // When combined with Spring Security, these roles will define what endpoints or
    // actions each user is permitted to perform.
}

