package com.smartfood.domain;

/**
 * Represents a menu item and its ordered quantity.
 */
public class OrderItem {

    private final MenuItem menuItem;
    private final int quantity;

    /**
     * Creates an order line.
     *
     * @param menuItem the selected menu item
     * @param quantity the requested quantity
     */
    public OrderItem(MenuItem menuItem, int quantity) {

        if (menuItem == null) {
            throw new IllegalArgumentException(
                    "Menu item cannot be null"
            );
        }

        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    /**
     * Returns the menu item of this line.
     *
     * @return the menu item
     */
    public MenuItem getMenuItem() {
        return menuItem;
    }

    /**
     * Returns the ordered quantity.
     *
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Calculates the subtotal for this order line.
     *
     * @return price multiplied by quantity
     */
    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }
}