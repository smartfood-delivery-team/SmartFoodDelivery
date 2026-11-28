package com.smartfood.domain;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
/** Scheduled delivery; stored dates may be in the past when subsequently read. */
public class ScheduledOrder extends Order {
    private final LocalDateTime scheduledFor;
    /**
     * Creates a scheduled order. The time must be in the future.
     *
     * @param id unique order ID
     * @param customer customer who placed the order
     * @param restaurant restaurant that prepares the order
     * @param items ordered items
     * @param address delivery address
     * @param time scheduled delivery time
     * @throws IllegalArgumentException if the time is missing or not in the future
     */
    public ScheduledOrder(String id,User customer,Restaurant restaurant,List<OrderItem> items,String address,LocalDateTime time) {
        this(id,customer,restaurant,items,address,time,Clock.systemDefaultZone(),false);
    }
    /**
     * Creates a scheduled order using the given clock. Useful for tests.
     *
     * @param id unique order ID
     * @param customer customer who placed the order
     * @param restaurant restaurant that prepares the order
     * @param items ordered items
     * @param address delivery address
     * @param time scheduled delivery time
     * @param clock clock used to check that the time is in the future
     */
    public ScheduledOrder(String id,User customer,Restaurant restaurant,List<OrderItem> items,String address,
                          LocalDateTime time,Clock clock) {
        this(id,customer,restaurant,items,address,time,clock,false);
    }
    private ScheduledOrder(String id,User customer,Restaurant restaurant,List<OrderItem> items,String address,
                           LocalDateTime time,Clock clock,boolean restoring) {
        super(id,customer,restaurant,items,address);
        if (time == null || clock == null) throw new IllegalArgumentException("Schedule and clock required");
        if (!restoring && !time.isAfter(LocalDateTime.now(clock)))
            throw new IllegalArgumentException("Scheduled delivery must be in the future");
        this.scheduledFor=time;
    }
    /**
     * Rebuilds a scheduled order from storage. The time may be in the past.
     *
     * @param id unique order ID
     * @param customer customer who placed the order
     * @param restaurant restaurant that prepares the order
     * @param items ordered items
     * @param address delivery address
     * @param time scheduled delivery time
     * @return the restored order
     */
    public static ScheduledOrder restore(String id,User customer,Restaurant restaurant,List<OrderItem> items,
                                         String address,LocalDateTime time) {
        return new ScheduledOrder(id,customer,restaurant,items,address,time,Clock.systemDefaultZone(),true);
    }
    /**
     * Returns the scheduled delivery time.
     *
     * @return the scheduled time
     */
    public LocalDateTime getScheduledFor() { return scheduledFor; }
    @Override public OrderType getOrderType() { return OrderType.SCHEDULED; }
}
