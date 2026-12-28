package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.CartItem;

import java.util.List;

// Spring Data JPA repository for CRUD operations on the shopping_cart table
@Repository
public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    // Load every cart row belonging to a user
    List<CartItem> findByUserId(int userId);

    // Look up a specific product row inside a user's cart
    CartItem findByUserIdAndProductId(int userId, int productId);

    // Delete all cart rows for a user (must be called inside a @Transactional method)
    void deleteByUserId(int userId);
}
