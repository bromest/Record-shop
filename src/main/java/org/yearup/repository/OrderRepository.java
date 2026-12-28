package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

// Spring Data JPA repository for CRUD operations on the orders table
@Repository
public interface OrderRepository extends JpaRepository<Order, Integer>
{
}
