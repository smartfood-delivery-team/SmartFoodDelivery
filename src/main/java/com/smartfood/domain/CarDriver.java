package com.smartfood.domain;
/**
 * Driver with a car. Can deliver up to 100 km and at most 40 items.
 */
public class CarDriver extends Driver {
    /**
     * Creates a new car driver.
     *
     * @param id unique driver ID
     * @param name driver name
     * @param available whether the driver is available
     * @param distance distance from the restaurant in km
     * @param eta estimated arrival time in minutes
     */
    public CarDriver(String id,String name,boolean available,double distance,int eta) { super(id,name,available,distance,eta); }
    @Override public DriverType getDriverType() { return DriverType.CAR; }
    @Override public boolean canDeliver(Order order) { return order != null && order.getDeliveryDistanceKm() <= 100.0 && totalItems(order) <= 40; }
    private int totalItems(Order order) { return order.getItems().stream().mapToInt(OrderItem::getQuantity).sum(); }
}
