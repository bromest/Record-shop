package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Business logic for checkout, order history retrieval, and order deletion.
 */
@Service
public class OrderService
{
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final ProductService productService;

    /**
     * Creates a new OrderService.
     *
     * @param orderRepository repository for {@code orders}
     * @param orderLineItemRepository repository for {@code order_line_items}
     * @param shoppingCartService service for reading and clearing the user's cart
     * @param profileService service for reading shipping address details
     * @param productService service for enriching order line items with product info
     */
    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        ProductService productService)
    {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.productService = productService;
    }

    /**
     * Converts a user's shopping cart into a persisted order and clears the cart atomically.
     *
     * @param userId ID of the user checking out
     * @return the newly created {@link Order}
     */
    @Transactional
    public Order checkout(int userId)
    {
        // 1. Load the user's cart and reject empty checkouts
        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        if (cart.getItems().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shopping cart is empty.");

        // 2. Load the user's profile to copy their shipping address onto the order
        Profile profile = profileService.getByUserId(userId);

        // 3. Build and save the parent order row
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setShippingAmount(BigDecimal.ZERO);

        if (profile != null)
        {
            order.setAddress(profile.getAddress());
            order.setCity(profile.getCity());
            order.setState(profile.getState());
            order.setZip(profile.getZip());
        }

        Order savedOrder = orderRepository.save(order);

        // 4. Validate and decrement stock, then create one order_line_items row per cart item
        for (ShoppingCartItem cartItem : cart.getItems().values())
        {
            Product product = productService.getById(cartItem.getProductId());
            if (product == null)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");

            if (product.getStock() < cartItem.getQuantity())
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Not enough stock for " + product.getName() + ". Only " + product.getStock() + " left."
                );

            product.setStock(product.getStock() - cartItem.getQuantity());
            productService.update(product.getProductId(), product);

            OrderLineItem lineItem = new OrderLineItem();
            lineItem.setOrderId(savedOrder.getOrderId());
            lineItem.setProductId(cartItem.getProductId());
            lineItem.setSalesPrice(cartItem.getProduct().getPrice());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setDiscount(cartItem.getDiscountPercent());
            orderLineItemRepository.save(lineItem);
        }

        // 5. Clear the user's cart now that the order is saved
        shoppingCartService.clearCart(userId);

        return savedOrder;
    }

    /**
     * Loads all orders for a user (newest first) with line-item product details and totals.
     *
     * @param userId ID of the user
     * @return list of {@link OrderSummaryDto} instances
     */
    public List<OrderSummaryDto> getOrdersByUserId(int userId)
    {
        List<Order> orders = new ArrayList<>(orderRepository.findByUserId(userId));
        orders.sort(Comparator.comparingInt(Order::getOrderId).reversed());

        List<OrderSummaryDto> summaries = new ArrayList<>();

        for (Order order : orders)
        {
            OrderSummaryDto summary = new OrderSummaryDto();
            summary.setOrderId(order.getOrderId());
            summary.setDate(order.getDate());
            summary.setAddress(order.getAddress());
            summary.setCity(order.getCity());
            summary.setState(order.getState());
            summary.setZip(order.getZip());
            summary.setShippingAmount(order.getShippingAmount());

            List<OrderLineItem> lineItems = orderLineItemRepository.findByOrderId(order.getOrderId());
            BigDecimal total = BigDecimal.ZERO;

            for (OrderLineItem li : lineItems)
            {
                Product product = productService.getById(li.getProductId());
                String name = product != null ? product.getName() : "Product #" + li.getProductId();
                String imageUrl = product != null ? product.getImageUrl() : "no-image.jpg";

                BigDecimal subTotal = li.getSalesPrice().multiply(BigDecimal.valueOf(li.getQuantity()));
                BigDecimal discountAmount = subTotal.multiply(li.getDiscount() != null ? li.getDiscount() : BigDecimal.ZERO);
                BigDecimal lineTotal = subTotal.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);

                total = total.add(lineTotal);
                summary.getItems().add(new OrderSummaryDto.OrderItemDto(
                        li.getProductId(),
                        name,
                        imageUrl,
                        li.getSalesPrice(),
                        li.getQuantity(),
                        li.getDiscount(),
                        lineTotal
                ));
            }

            summary.setTotal(total.add(order.getShippingAmount() != null ? order.getShippingAmount() : BigDecimal.ZERO)
                                  .setScale(2, RoundingMode.HALF_UP));
            summaries.add(summary);
        }

        return summaries;
    }

    /**
     * Deletes a single order owned by the given user, restores stock for every line item,
     * and removes line items before deleting the order row.
     *
     * @param userId ID of the requesting user
     * @param orderId ID of the order to delete
     */
    @Transactional
    public void deleteOrder(int userId, int orderId)
    {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));

        if (order.getUserId() != userId)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own orders.");

        // Restore product stock before deleting the order's line items
        List<OrderLineItem> lineItems = orderLineItemRepository.findByOrderId(orderId);
        for (OrderLineItem li : lineItems)
        {
            Product product = productService.getById(li.getProductId());
            if (product != null)
            {
                product.setStock(product.getStock() + li.getQuantity());
                productService.update(product.getProductId(), product);
            }
        }

        orderLineItemRepository.deleteByOrderId(orderId);
        orderRepository.deleteById(orderId);
    }
}
