package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Product;

import java.util.List;

/**
 * Spring Data JPA repository for CRUD operations on the {@code products} table.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>
{
    /**
     * Returns all products belonging to the given {@code category_id}.
     *
     * @param categoryId category identifier
     * @return list of matching products
     */
    List<Product> findByCategoryId(int categoryId);
}
