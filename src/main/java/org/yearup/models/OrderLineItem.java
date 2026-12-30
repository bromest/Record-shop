package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * JPA entity mapped to the {@code order_line_items} table (one row per product in an order).
 */
@Entity
@Table(name = "order_line_items")
public class OrderLineItem
{
    // Primary key generated automatically by MySQL AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id")
    private int orderLineItemId;

    // Foreign key referencing orders.order_id (parent order)
    @Column(name = "order_id")
    private int orderId;

    // Foreign key referencing products.product_id
    @Column(name = "product_id")
    private int productId;

    // Price snapshot at the time of purchase (preserved even if the product price changes later)
    @Column(name = "sales_price")
    private BigDecimal salesPrice;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "discount")
    private BigDecimal discount = BigDecimal.ZERO;

    public OrderLineItem()
    {
    }

    public int getOrderLineItemId()
    {
        return orderLineItemId;
    }

    public void setOrderLineItemId(int orderLineItemId)
    {
        this.orderLineItemId = orderLineItemId;
    }

    public int getOrderId()
    {
        return orderId;
    }

    public void setOrderId(int orderId)
    {
        this.orderId = orderId;
    }

    public int getProductId()
    {
        return productId;
    }

    public void setProductId(int productId)
    {
        this.productId = productId;
    }

    public BigDecimal getSalesPrice()
    {
        return salesPrice;
    }

    public void setSalesPrice(BigDecimal salesPrice)
    {
        this.salesPrice = salesPrice;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public void setQuantity(int quantity)
    {
        this.quantity = quantity;
    }

    public BigDecimal getDiscount()
    {
        return discount;
    }

    public void setDiscount(BigDecimal discount)
    {
        this.discount = discount;
    }
}
