package com.smartfood.domain;
/**
 * Vehicle types that a delivery driver can use.
 */
public enum DriverType {
    /** General driver with no vehicle limits. */
    GENERAL,
    /** Bicycle driver for short trips with few items. */
    BICYCLE,
    /** Motorcycle driver for medium distances. */
    MOTORCYCLE,
    /** Car driver for long distances and large orders. */
    CAR,
    /** Electric vehicle driver limited by battery range. */
    ELECTRIC_VEHICLE
}
