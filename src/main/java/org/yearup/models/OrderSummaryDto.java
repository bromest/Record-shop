package org.yearup.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * API response DTO combining an {@link Order} header with its line items and computed total.
 */
public class OrderSummaryDto
{
    private int orderId;
    private LocalDateTime date;
    private String address = "";
    private String city = "";
    private String state = "";
    private String zip = "";
    private BigDecimal shippingAmount = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private List<OrderItemDto> items = new ArrayList<>();

    public static class OrderItemDto
    {
        private int productId;
        private String productName;
        private String imageUrl;
        private BigDecimal salesPrice;
        private int quantity;
        private BigDecimal discount;
        private BigDecimal lineTotal;

        public OrderItemDto()
        {
        }

        public OrderItemDto(int productId, String productName, String imageUrl,
                            BigDecimal salesPrice, int quantity, BigDecimal discount, BigDecimal lineTotal)
        {
            this.productId = productId;
            this.productName = productName;
            this.imageUrl = imageUrl;
            this.salesPrice = salesPrice;
            this.quantity = quantity;
            this.discount = discount;
            this.lineTotal = lineTotal;
        }

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

        public BigDecimal getSalesPrice() { return salesPrice; }
        public void setSalesPrice(BigDecimal salesPrice) { this.salesPrice = salesPrice; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public BigDecimal getDiscount() { return discount; }
        public void setDiscount(BigDecimal discount) { this.discount = discount; }

        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    public BigDecimal getShippingAmount() { return shippingAmount; }
    public void setShippingAmount(BigDecimal shippingAmount) { this.shippingAmount = shippingAmount; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }
}
