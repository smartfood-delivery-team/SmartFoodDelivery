package com.smartfood.domain;
/**
 * Types of orders supported by the system.
 */
public enum OrderType {
    /** Regular order delivered as soon as possible. */
    STANDARD,
    /** Priority order with an extra fee. */
    EXPRESS,
    /** Order delivered at a chosen future time. */
    SCHEDULED
}
