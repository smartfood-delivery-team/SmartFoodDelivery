package com.smartfood.pricing;

/**
 * Applies a 15% surcharge for express delivery.
 */
public class ExpressPricingStrategy implements PricingStrategy {

    /**
     * Creates an express pricing strategy.
     */
    public ExpressPricingStrategy() {
        // No initialization required.
    }

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.15;
    }
}