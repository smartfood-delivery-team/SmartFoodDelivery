package com.smartfood.domain;
import java.util.List;
/** Sprint 5 StandardOrder subtype. */
public class StandardOrder extends Order {
    /**
     * Creates a standard order.
     *
     * @param id unique order ID
     * @param customer customer who placed the order
     * @param restaurant restaurant that prepares the order
     * @param items ordered items
     * @param deliveryAddress delivery address
     */
    public StandardOrder(String id, User customer, Restaurant restaurant, List<OrderItem> items, String deliveryAddress) {
        super(id,customer,restaurant,items,deliveryAddress);
    }
    @Override public OrderType getOrderType() { return OrderType.STANDARD; }
    
}
