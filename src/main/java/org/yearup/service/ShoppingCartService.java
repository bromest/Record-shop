package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

/**
 * Business logic for loading, adding, updating, and clearing a user's shopping cart.
 */
@Service
public class ShoppingCartService
{
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    /**
     * Creates a new ShoppingCartService.
     *
     * @param shoppingCartRepository repository for cart row persistence
     * @param productService service for enriching cart rows with product details
     */
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    /**
     * Loads a user's cart rows and attaches full product details for each item.
     *
     * @param userId ID of the user
     * @return the populated {@link ShoppingCart}
     */
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);

        for (CartItem row : rows)
        {
            Product product = productService.getById(row.getProductId());
            if (product != null)
            {
                ShoppingCartItem item = new ShoppingCartItem();
                item.setProduct(product);
                item.setQuantity(row.getQuantity());
                cart.add(item);
            }
        }

        return cart;
    }

    /**
     * Adds a product with quantity {@code 1}, or increments the quantity if already in the cart.
     * Rejects requests that would exceed available product stock.
     *
     * @param userId ID of the user
     * @param productId ID of the product to add
     * @return the updated shopping cart
     */
    public ShoppingCart addProduct(int userId, int productId)
    {
        Product product = productService.getById(productId);
        if (product == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
        }

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        int newQuantity = existing == null ? 1 : existing.getQuantity() + 1;

        if (newQuantity > product.getStock())
        {
            String msg = product.getStock() <= 0
                    ? product.getName() + " is out of stock."
                    : "Only " + product.getStock() + " in stock for " + product.getName() + ".";
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
        }

        if (existing == null)
        {
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setProductId(productId);
            newItem.setQuantity(1);
            shoppingCartRepository.save(newItem);
        }
        else
        {
            existing.setQuantity(newQuantity);
            shoppingCartRepository.save(existing);
        }

        return getByUserId(userId);
    }

    /**
     * Updates the quantity of an existing cart item; deletes the row when quantity is {@code <= 0}.
     * Rejects quantities that exceed available product stock.
     *
     * @param userId ID of the user
     * @param productId ID of the product to update
     * @param quantity new quantity
     * @return the updated cart, or {@code null} if the item is not in the cart
     */
    public ShoppingCart updateProductQuantity(int userId, int productId, int quantity)
    {
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existing == null)
            return null;

        if (quantity <= 0)
        {
            shoppingCartRepository.delete(existing);
        }
        else
        {
            Product product = productService.getById(productId);
            if (product != null && quantity > product.getStock())
            {
                String msg = product.getStock() <= 0
                        ? product.getName() + " is out of stock."
                        : "Only " + product.getStock() + " in stock for " + product.getName() + ".";
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
            }

            existing.setQuantity(quantity);
            shoppingCartRepository.save(existing);
        }

        return getByUserId(userId);
    }

    /**
     * Removes all items from a user's cart inside a transaction.
     *
     * @param userId ID of the user
     * @return an empty {@link ShoppingCart}
     */
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return new ShoppingCart();
    }
}
