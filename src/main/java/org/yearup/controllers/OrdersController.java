package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderSummaryDto;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

/**
 * REST controller for viewing, placing, and deleting the authenticated user's orders at {@code /orders}.
 */
@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController
{
    private final OrderService orderService;
    private final UserService userService;

    /**
     * Creates a new OrdersController.
     *
     * @param orderService service handling order creation, lookup, and deletion
     * @param userService service resolving authenticated users
     */
    public OrdersController(OrderService orderService, UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    /**
     * Returns the authenticated user's order history, newest first.
     *
     * @param principal authenticated security principal
     * @return list of order summaries with line items and totals
     */
    @GetMapping("")
    public List<OrderSummaryDto> getOrders(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return orderService.getOrdersByUserId(user.getId());
    }

    /**
     * Converts the authenticated user's shopping cart into a persisted order.
     *
     * @param principal authenticated security principal
     * @return 201 Created with the saved order
     */
    @PostMapping("")
    public ResponseEntity<Order> checkout(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        Order created = orderService.checkout(user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Deletes an order owned by the authenticated user.
     *
     * @param principal authenticated security principal
     * @param orderId ID of the order to delete
     * @return 204 No Content
     */
    @DeleteMapping("{orderId}")
    public ResponseEntity<Void> deleteOrder(Principal principal, @PathVariable int orderId)
    {
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        orderService.deleteOrder(user.getId(), orderId);
        return ResponseEntity.noContent().build();
    }
}
