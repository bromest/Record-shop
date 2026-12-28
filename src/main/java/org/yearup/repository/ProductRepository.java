package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Product;

import java.util.List;

// Spring Data JPA repository for CRUD operations on the products table
@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>
{
    // Derived query: returns all products belonging to the given category_id
    List<Product> findByCategoryId(int categoryId);
}
