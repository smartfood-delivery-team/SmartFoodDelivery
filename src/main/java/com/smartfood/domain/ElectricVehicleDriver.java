package com.smartfood.domain;
/**
 * Driver with an electric vehicle. Can deliver only if the battery
 * range covers the round trip plus a 20% safety margin.
 */
public class ElectricVehicleDriver extends Driver {
    private final double remainingRangeKm;
    /**
     * Creates a new electric vehicle driver.
     *
     * @param id unique driver ID
     * @param name driver name
     * @param available whether the driver is available
     * @param distance distance from the restaurant in km
     * @param eta estimated arrival time in minutes
     * @param remainingRangeKm remaining battery range in km
     */
    public ElectricVehicleDriver(String id,String name,boolean available,double distance,int eta,double remainingRangeKm) {
        super(id,name,available,distance,eta);
        if (!Double.isFinite(remainingRangeKm) || remainingRangeKm < 0)
            throw new IllegalArgumentException("Invalid battery range");
        this.remainingRangeKm=remainingRangeKm;
    }
    @Override public DriverType getDriverType() { return DriverType.ELECTRIC_VEHICLE; }
    @Override public double getRemainingRangeKm() { return remainingRangeKm; }
    @Override public boolean canDeliver(Order order) {
        // Round-trip range with 20% safety margin.
        return order != null && remainingRangeKm >= order.getDeliveryDistanceKm()*2.4;
    }
}
