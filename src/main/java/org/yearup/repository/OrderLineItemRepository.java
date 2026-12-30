package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.OrderLineItem;

import java.util.List;

/**
 * Spring Data JPA repository for CRUD operations on the {@code order_line_items} table.
 */
@Repository
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer>
{
    List<OrderLineItem> findByOrderId(int orderId);

    void deleteByOrderId(int orderId);
}
