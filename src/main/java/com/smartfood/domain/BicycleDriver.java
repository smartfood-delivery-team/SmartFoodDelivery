package com.smartfood.domain;
/**
 * Driver on a bicycle. Can deliver up to 5 km and at most 4 items.
 */
public class BicycleDriver extends Driver {
    /**
     * Creates a new bicycle driver.
     *
     * @param id unique driver ID
     * @param name driver name
     * @param available whether the driver is available
     * @param distance distance from the restaurant in km
     * @param eta estimated arrival time in minutes
     */
    public BicycleDriver(String id,String name,boolean available,double distance,int eta) { super(id,name,available,distance,eta); }
    @Override public DriverType getDriverType() { return DriverType.BICYCLE; }
    @Override public boolean canDeliver(Order order) { return order != null && order.getDeliveryDistanceKm() <= 5.0 && totalItems(order) <= 4; }
    private int totalItems(Order order) { return order.getItems().stream().mapToInt(OrderItem::getQuantity).sum(); }
}
