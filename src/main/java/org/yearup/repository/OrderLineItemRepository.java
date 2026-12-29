package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.OrderLineItem;

// Spring Data JPA repository for CRUD operations on the order_line_items table
@Repository
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer>
{
    void deleteByOrderId(int orderId);
}
