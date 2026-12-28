package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

// REST controller for http://localhost:8080/orders
// only logged in users can check out their own cart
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
}
