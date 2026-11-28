package com.smartfood.service;

import com.smartfood.domain.Driver;
import java.util.Comparator;
import java.util.List;

/**
 * Selects the nearest available delivery driver.
 */
public class NearestDriverStrategy implements DriverSelectionStrategy {

    /**
     * Creates a strategy that picks the nearest driver.
     */
    public NearestDriverStrategy() {
        // No initialization required.
    }

    @Override
    public Driver selectDriver(List<Driver> drivers) {

        if (drivers == null) {
            throw new IllegalArgumentException(
                "Driver list cannot be null"
            );
        }

        return drivers.stream()
                .filter(Driver::isAvailable)
                .min(Comparator.comparingDouble(Driver::getDistance))
                .orElse(null);
    }
}