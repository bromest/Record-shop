package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Profile;

/**
 * Spring Data JPA repository for CRUD operations on the {@code profiles} table (keyed by {@code user_id}).
 */
@Repository
public interface ProfileRepository extends JpaRepository<Profile, Integer>
{
}
