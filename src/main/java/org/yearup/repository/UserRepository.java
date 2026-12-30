package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.User;

/**
 * Spring Data JPA repository for CRUD operations on the {@code users} table.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer>
{
    /**
     * Looks up a user account by unique username.
     *
     * @param username username to search for
     * @return the matching {@link User}, or {@code null} if not found
     */
    User findByUsername(String username);

    /**
     * Checks whether a username is already registered.
     *
     * @param username username to check
     * @return {@code true} if the username exists
     */
    boolean existsByUsername(String username);
}
