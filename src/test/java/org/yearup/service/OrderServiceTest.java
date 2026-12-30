package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OrderService} verifying checkout stock updates, cancellation restocks, and ownership checks.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest
{
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderLineItemRepository orderLineItemRepository;

    @Mock
    private ShoppingCartService shoppingCartService;

    @Mock
    private ProfileService profileService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderService orderService;

    /**
     * Verifies that checking out decrements product stock, saves line items, and clears the cart.
     */
    @Test
    void checkout_decrementsProductStockAndClearsCart()
    {
        Product product = new Product(1, "Mulatu Vinyl", new BigDecimal("34.99"), 1, "Desc", "Jazz", 5, false, "m.jpg");
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(2);
        ShoppingCart cart = new ShoppingCart();
        cart.add(item);

        when(shoppingCartService.getByUserId(10)).thenReturn(cart);
        when(profileService.getByUserId(10)).thenReturn(new Profile());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setOrderId(100);
            return o;
        });
        when(productService.getById(1)).thenReturn(product);

        Order saved = orderService.checkout(10);

        assertEquals(100, saved.getOrderId());
        assertEquals(3, product.getStock());
        verify(productService).update(1, product);
        verify(orderLineItemRepository).save(any(OrderLineItem.class));
        verify(shoppingCartService).clearCart(10);
    }

    /**
     * Verifies that checking out fails with {@code 400 Bad Request} when stock is insufficient.
     */
    @Test
    void checkout_insufficientStock_throwsBadRequest()
    {
        Product product = new Product(1, "Rare Vinyl", new BigDecimal("99.99"), 1, "Desc", "Jazz", 1, false, "r.jpg");
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(3);
        ShoppingCart cart = new ShoppingCart();
        cart.add(item);

        when(shoppingCartService.getByUserId(10)).thenReturn(cart);
        when(profileService.getByUserId(10)).thenReturn(new Profile());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productService.getById(1)).thenReturn(product);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout(10)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(shoppingCartService, never()).clearCart(10);
    }

    /**
     * Verifies that checking out with an empty cart throws {@code 400 Bad Request}.
     */
    @Test
    void checkout_emptyCart_throwsBadRequest()
    {
        when(shoppingCartService.getByUserId(10)).thenReturn(new ShoppingCart());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout(10)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    /**
     * Verifies that deleting an owned order restores stock for each line item before removing rows.
     */
    @Test
    void deleteOrder_restoresStockAndDeletesRows()
    {
        Order order = new Order();
        order.setOrderId(55);
        order.setUserId(10);

        OrderLineItem lineItem = new OrderLineItem();
        lineItem.setOrderId(55);
        lineItem.setProductId(1);
        lineItem.setQuantity(2);

        Product product = new Product(1, "Mulatu Vinyl", new BigDecimal("34.99"), 1, "Desc", "Jazz", 3, false, "m.jpg");

        when(orderRepository.findById(55)).thenReturn(Optional.of(order));
        when(orderLineItemRepository.findByOrderId(55)).thenReturn(List.of(lineItem));
        when(productService.getById(1)).thenReturn(product);

        orderService.deleteOrder(10, 55);

        assertEquals(5, product.getStock());
        verify(productService).update(1, product);
        verify(orderLineItemRepository).deleteByOrderId(55);
        verify(orderRepository).deleteById(55);
    }

    /**
     * Verifies that attempting to delete another user's order throws {@code 403 Forbidden}.
     */
    @Test
    void deleteOrder_otherUsersOrder_throwsForbidden()
    {
        Order order = new Order();
        order.setOrderId(55);
        order.setUserId(99);

        when(orderRepository.findById(55)).thenReturn(Optional.of(order));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderService.deleteOrder(10, 55)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(orderRepository, never()).deleteById(55);
    }
}
