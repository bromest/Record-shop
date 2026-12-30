package org.yearup.models;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * In-memory API response model mapping {@code productId} to {@link ShoppingCartItem}.
 */
public class ShoppingCart
{
    private Map<Integer, ShoppingCartItem> items = new HashMap<>();

    public Map<Integer, ShoppingCartItem> getItems()
    {
        return items;
    }

    public void setItems(Map<Integer, ShoppingCartItem> items)
    {
        this.items = items;
    }

    public boolean contains(int productId)
    {
        return items.containsKey(productId);
    }

    public void add(ShoppingCartItem item)
    {
        items.put(item.getProductId(), item);
    }

    public ShoppingCartItem get(int productId)
    {
        return items.get(productId);
    }

    // Sum each item's line total to compute the cart total exposed in JSON
    public BigDecimal getTotal()
    {
        BigDecimal total = items.values()
                            .stream()
                            .map(ShoppingCartItem::getLineTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total;
    }

}
