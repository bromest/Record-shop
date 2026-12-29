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

// REST controller for http://localhost:8080/orders
// only logged in users can check out their own cart or view their orders
@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController
{
    private final OrderService orderService;
    private final UserService userService;

    public OrdersController(OrderService orderService, UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    // GET /orders - returns the logged-in user's order history (newest first)
    @GetMapping("")
    public List<OrderSummaryDto> getOrders(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return orderService.getOrdersByUserId(user.getId());
    }

    // POST /orders - converts the logged-in user's cart into an order and returns 201 Created
    @PostMapping("")
    public ResponseEntity<Order> checkout(Principal principal)
    {
        // Resolve the authenticated username from the JWT Principal to a database user ID
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        Order created = orderService.checkout(user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // DELETE /orders/{orderId} - deletes one of the logged-in user's orders (204 No Content)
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
