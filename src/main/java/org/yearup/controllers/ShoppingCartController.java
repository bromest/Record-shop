package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// REST controller for http://localhost:8080/cart
// only logged in users should have access to these actions
@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    private int getCurrentUserId(Principal principal)
    {
        // get the currently logged in username and find the database user
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }

    // each method in this controller requires a Principal object as a parameter
    @GetMapping("")
    public ShoppingCart getCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);

        // use the shoppingCartService to get all items in the cart and return the cart
        return shoppingCartService.getByUserId(userId);
    }

    // POST method to add a product to the cart:
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    // returns the updated cart with status 201 Created
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProductToCart(Principal principal, @PathVariable int productId)
    {
        int userId = getCurrentUserId(principal);
        ShoppingCart updatedCart = shoppingCartService.addProduct(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedCart);
    }

    // PUT method to update an existing product in the cart:
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)
    @PutMapping("products/{productId}")
    public ShoppingCart updateProductInCart(Principal principal,
                                            @PathVariable int productId,
                                            @RequestBody ShoppingCartItem item)
    {
        int userId = getCurrentUserId(principal);
        ShoppingCart updatedCart = shoppingCartService.updateProductQuantity(userId, productId, item.getQuantity());

        if (updatedCart == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in cart.");

        return updatedCart;
    }

    // DELETE method to clear all products from the current user's cart:
    // https://localhost:8080/cart  - returns the (now empty) cart so the front end can refresh it (200 OK)
    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.clearCart(userId);
    }
}
