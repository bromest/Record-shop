package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.CartItem;

import java.util.List;

/**
 * Spring Data JPA repository for CRUD operations on the {@code shopping_cart} table.
 */
@Repository
public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    /**
     * Loads every cart row belonging to a user.
     *
     * @param userId ID of the user
     * @return list of cart item rows
     */
    List<CartItem> findByUserId(int userId);

    /**
     * Looks up a specific product row inside a user's cart.
     *
     * @param userId ID of the user
     * @param productId ID of the product
     * @return the matching {@link CartItem}, or {@code null} if not present
     */
    CartItem findByUserIdAndProductId(int userId, int productId);

    /**
     * Deletes all cart rows for a user (must be called inside a {@code @Transactional} method).
     *
     * @param userId ID of the user
     */
    void deleteByUserId(int userId);
}
