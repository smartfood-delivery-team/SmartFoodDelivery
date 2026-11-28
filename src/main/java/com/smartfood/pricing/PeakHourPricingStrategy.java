package com.smartfood.pricing;

/**
 * Applies a 20% surcharge during peak hours.
 */
public class PeakHourPricingStrategy implements PricingStrategy {

    /**
     * Creates a peak-hour pricing strategy.
     */
    public PeakHourPricingStrategy() {
        // No initialization required.
    }

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.20;
    }
}