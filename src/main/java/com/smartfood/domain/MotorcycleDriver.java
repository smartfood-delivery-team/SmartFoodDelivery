package com.smartfood.domain;
/**
 * Driver on a motorcycle. Can deliver up to 15 km and at most 12 items.
 */
public class MotorcycleDriver extends Driver {
    /**
     * Creates a new motorcycle driver.
     *
     * @param id unique driver ID
     * @param name driver name
     * @param available whether the driver is available
     * @param distance distance from the restaurant in km
     * @param eta estimated arrival time in minutes
     */
    public MotorcycleDriver(String id,String name,boolean available,double distance,int eta) { super(id,name,available,distance,eta); }
    @Override public DriverType getDriverType() { return DriverType.MOTORCYCLE; }
    @Override public boolean canDeliver(Order order) { return order != null && order.getDeliveryDistanceKm() <= 15.0 && totalItems(order) <= 12; }
    private int totalItems(Order order) { return order.getItems().stream().mapToInt(OrderItem::getQuantity).sum(); }
}
