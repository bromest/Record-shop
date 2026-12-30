package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

import java.util.List;

/**
 * Spring Data JPA repository for CRUD operations on the {@code orders} table.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Integer>
{
    List<Order> findByUserId(int userId);

    void deleteByUserId(int userId);
}
