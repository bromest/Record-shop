package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.User;

// Spring Data JPA repository for CRUD operations on the users table
@Repository
public interface UserRepository extends JpaRepository<User, Integer>
{
    // Look up a user account by unique username
    User findByUsername(String username);

    // Check whether a username is already registered
    boolean existsByUsername(String username);
}
