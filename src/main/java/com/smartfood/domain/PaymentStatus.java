package com.smartfood.domain;

/**
 * Represents the payment status of an order.
 */
public enum PaymentStatus {

    /** Payment has not been made yet. */
    UNPAID,
    /** Payment completed successfully. */
    PAID,
    /** Payment attempt failed. */
    FAILED
}