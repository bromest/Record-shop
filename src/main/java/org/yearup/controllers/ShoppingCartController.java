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

/**
 * REST controller for the authenticated user's shopping cart at {@code /cart}.
 */
@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    /**
     * Creates a new ShoppingCartController.
     *
     * @param shoppingCartService service managing cart persistence
     * @param userService service resolving authenticated users
     */
    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    /**
     * Resolves the authenticated JWT principal to a database user ID.
     *
     * @param principal authenticated security principal
     * @return the user's database ID
     */
    private int getCurrentUserId(Principal principal)
    {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }

    /**
     * Returns all items currently in the authenticated user's cart.
     *
     * @param principal authenticated security principal
     * @return the user's shopping cart
     */
    @GetMapping("")
    public ShoppingCart getCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    /**
     * Adds a product to the cart (or increments its quantity if already present).
     *
     * @param principal authenticated security principal
     * @param productId ID of the product to add
     * @return 201 Created with the updated shopping cart
     */
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProductToCart(Principal principal, @PathVariable int productId)
    {
        int userId = getCurrentUserId(principal);
        ShoppingCart updatedCart = shoppingCartService.addProduct(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedCart);
    }

    /**
     * Updates the quantity of an existing product in the user's cart.
     *
     * @param principal authenticated security principal
     * @param productId ID of the product to update
     * @param item request body supplying the new quantity
     * @return the updated cart, or 404 if the product is not in the cart
     */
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

    /**
     * Removes all items from the authenticated user's cart.
     *
     * @param principal authenticated security principal
     * @return the now-empty shopping cart
     */
    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.clearCart(userId);
    }
}
