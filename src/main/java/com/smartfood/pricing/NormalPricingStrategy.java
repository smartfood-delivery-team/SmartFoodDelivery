package com.smartfood.pricing;

/**
 * Applies normal pricing without adjustments.
 */
public class NormalPricingStrategy implements PricingStrategy {

    /**
     * Creates a normal pricing strategy.
     */
    public NormalPricingStrategy() {
        // No initialization required.
    }

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice;
    }
}