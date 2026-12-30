package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Category;

/**
 * Spring Data JPA repository for CRUD operations on the {@code categories} table.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer>
{
}
