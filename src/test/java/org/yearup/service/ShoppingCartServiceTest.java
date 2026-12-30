package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ShoppingCartService} verifying stock-limit guards and item deletion.
 */
@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest
{
    @Mock
    private ShoppingCartRepository shoppingCartRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    /**
     * Ensures adding a product that would exceed available stock throws {@code 400 Bad Request}.
     */
    @Test
    void addProduct_exceedingStock_throwsBadRequest()
    {
        Product product = new Product(1, "Mulatu Vinyl", new BigDecimal("34.99"), 1, "Desc", "Jazz", 2, false, "m.jpg");
        CartItem existing = new CartItem();
        existing.setUserId(10);
        existing.setProductId(1);
        existing.setQuantity(2);

        when(productService.getById(1)).thenReturn(product);
        when(shoppingCartRepository.findByUserIdAndProductId(10, 1)).thenReturn(existing);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shoppingCartService.addProduct(10, 1)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(shoppingCartRepository, never()).save(existing);
    }

    /**
     * Ensures adding a non-existent product throws {@code 404 Not Found}.
     */
    @Test
    void addProduct_missingProduct_throwsNotFound()
    {
        when(productService.getById(99)).thenReturn(null);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shoppingCartService.addProduct(10, 99)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    /**
     * Ensures updating a cart item quantity above available stock throws {@code 400 Bad Request}.
     */
    @Test
    void updateProductQuantity_exceedingStock_throwsBadRequest()
    {
        Product product = new Product(1, "Zimita CD", new BigDecimal("15.99"), 2, "Desc", "Pop", 3, false, "z.jpg");
        CartItem existing = new CartItem();
        existing.setUserId(10);
        existing.setProductId(1);
        existing.setQuantity(1);

        when(shoppingCartRepository.findByUserIdAndProductId(10, 1)).thenReturn(existing);
        when(productService.getById(1)).thenReturn(product);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shoppingCartService.updateProductQuantity(10, 1, 4)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(shoppingCartRepository, never()).save(existing);
    }

    /**
     * Ensures setting quantity to {@code 0} deletes the cart row from persistence.
     */
    @Test
    void updateProductQuantity_zeroOrNegative_deletesItem()
    {
        CartItem existing = new CartItem();
        existing.setUserId(10);
        existing.setProductId(1);
        existing.setQuantity(1);

        when(shoppingCartRepository.findByUserIdAndProductId(10, 1)).thenReturn(existing);
        when(shoppingCartRepository.findByUserId(10)).thenReturn(List.of());

        shoppingCartService.updateProductQuantity(10, 1, 0);

        verify(shoppingCartRepository).delete(existing);
    }
}
