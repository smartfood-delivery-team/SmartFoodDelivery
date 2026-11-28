package com.smartfood.domain;

/** Lifecycle states of an order. */
public enum OrderStatus {
    /** Order was placed and waits for confirmation. */
    PENDING,
    /** Restaurant confirmed the order. */
    CONFIRMED,
    /** Restaurant is preparing the food. */
    PREPARING,
    /** Food is ready for pickup. */
    READY,
    /** Driver is delivering the order. */
    OUT_FOR_DELIVERY,
    /** Order reached the customer. */
    DELIVERED,
    /** Order was cancelled. */
    CANCELLED
}