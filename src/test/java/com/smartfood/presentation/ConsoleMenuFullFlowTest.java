package com.smartfood.presentation;

import com.smartfood.domain.BicycleDriver;
import com.smartfood.domain.CarDriver;
import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderItem;
import com.smartfood.domain.OrderStatus;
import com.smartfood.domain.PaymentStatus;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.Role;
import com.smartfood.domain.User;

import com.smartfood.pricing.ExpressPricingStrategy;
import com.smartfood.pricing.NormalPricingStrategy;
import com.smartfood.pricing.PeakHourPricingStrategy;
import com.smartfood.pricing.PromotionalPricingStrategy;

import com.smartfood.repository.DriverRepository;
import com.smartfood.repository.InMemoryOrderRepository;
import com.smartfood.repository.InMemoryRestaurantRepository;
import com.smartfood.repository.InMemoryUserRepository;
import com.smartfood.repository.OrderRepository;
import com.smartfood.repository.RestaurantRepository;
import com.smartfood.repository.UserRepository;

import com.smartfood.security.PasswordHasher;

import com.smartfood.service.AuthService;
import com.smartfood.service.CustomerNotificationObserver;
import com.smartfood.service.DriverService;
import com.smartfood.service.NearestDriverStrategy;
import com.smartfood.service.OrderNotificationService;
import com.smartfood.service.OrderService;
import com.smartfood.service.PaymentService;
import com.smartfood.service.RestaurantService;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Drives the full ConsoleMenu (Sprints 2-5) with simulated keyboard input:
 * ordering, order history, cancellation, driver management,
 * status updates, delivery fees, pricing strategies and cash payments.
 */
class ConsoleMenuFullFlowTest {

    private static String customerHash;
    private static String managerHash;

    private OrderRepository orderRepository;
    private OrderService orderService;
    private DriverRepository driverRepository;
    private DriverService driverService;
    private PaymentService paymentService;
    private AuthService authService;
    private RestaurantService restaurantService;

    private Restaurant pizzaHouse;
    private MenuItem margherita;

    private final User lana = new User("lana", "x", Role.CUSTOMER);
    private final User sara = new User("sara", "x", Role.CUSTOMER);

    @BeforeAll
    static void hashPasswordsOnce() {
        PasswordHasher hasher = new PasswordHasher();
        customerHash = hasher.hash("1234");
        managerHash = hasher.hash("admin123");
    }

    @BeforeEach
    void setUp() {

        PasswordHasher hasher = new PasswordHasher();

        UserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(new User("lana", customerHash, Role.CUSTOMER));
        userRepository.save(new User("admin", managerHash, Role.MANAGER));
        authService = new AuthService(userRepository, hasher);

        RestaurantRepository restaurantRepository =
                new InMemoryRestaurantRepository();

        pizzaHouse = new Restaurant("Pizza House", true, "Nablus", 30.0);
        margherita = new MenuItem("Margherita", 25.0, true);
        pizzaHouse.addMenuItem(margherita);
        pizzaHouse.addMenuItem(new MenuItem("Pepperoni", 30.0, false));

        Restaurant emptyKitchen =
                new Restaurant("Empty Kitchen", true, "Nablus", 0.0);
        emptyKitchen.addMenuItem(new MenuItem("Soup", 10.0, false));

        Restaurant closedCafe =
                new Restaurant("Closed Cafe", false, "Nablus", 10.0);

        restaurantRepository.save(pizzaHouse);
        restaurantRepository.save(emptyKitchen);
        restaurantRepository.save(closedCafe);
        restaurantService = new RestaurantService(restaurantRepository);

        orderRepository = new InMemoryOrderRepository();

        OrderNotificationService notifications =
                new OrderNotificationService();
        notifications.addObserver(new CustomerNotificationObserver());

        orderService = new OrderService(orderRepository, notifications);

        driverRepository = new DriverRepository();
        driverRepository.save(new BicycleDriver("D1", "Omar", true, 2.0, 15));
        driverRepository.save(new CarDriver("D2", "Khaled", true, 4.0, 8));

        driverService = new DriverService(
                driverRepository,
                new NearestDriverStrategy(),
                notifications
        );

        paymentService = new PaymentService();
    }

    // ==========================================
    // HELPERS
    // ==========================================

    /** Joins lines into simulated keyboard input. */
    private static String in(List<String> lines) {
        return String.join("\n", lines) + "\n";
    }

    private static List<String> script(String... steps) {
        return new ArrayList<>(List.of(steps));
    }

    private static List<String> customerScript(String... steps) {
        List<String> lines = script("1", "lana", "1234");
        lines.addAll(List.of(steps));
        lines.add("0");
        return lines;
    }

    private static List<String> managerScript(String... steps) {
        List<String> lines = script("1", "admin", "admin123");
        lines.addAll(List.of(steps));
        lines.add("0");
        return lines;
    }

    private String run(List<String> lines) {
        return execute(
                in(lines),
                restaurantService,
                orderService,
                driverService,
                paymentService
        );
    }

    private String execute(
            String input,
            RestaurantService restaurants,
            OrderService orders,
            DriverService drivers,
            PaymentService payments
    ) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (
                Scanner scanner = new Scanner(input);
                PrintStream testOut = new PrintStream(
                        outputStream, true, StandardCharsets.UTF_8)
        ) {

            System.setOut(testOut);

            new ConsoleMenu(
                    authService,
                    restaurants,
                    orders,
                    drivers,
                    orderRepository,
                    payments,
                    scanner
            ).start();

        } finally {
            System.setOut(originalOut);
        }

        return outputStream.toString(StandardCharsets.UTF_8);
    }

    private static void assertContains(String output, String expected) {
        assertTrue(
                output.contains(expected),
                "Expected output to contain: \"" + expected
                        + "\"\n--- actual output ---\n" + output
        );
    }

    /** Creates a pending 2 x Margherita (50.00) order for the given customer. */
    private Order seedOrder(User customer) {
        return orderService.placeOrder(
                customer,
                pizzaHouse,
                List.of(new OrderItem(margherita, 2)),
                "Rafidia",
                "Nablus"
        );
    }

    private static String futureTime() {
        return LocalDateTime.now()
                .plusDays(1)
                .withSecond(0)
                .withNano(0)
                .toString();
    }

    private static String pastTime() {
        return LocalDateTime.now()
                .minusDays(1)
                .withSecond(0)
                .withNano(0)
                .toString();
    }

    // ==========================================
    // CUSTOMER: PLACE ORDER
    // ==========================================

    @Test
    void customerPlacesStandardOrder() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus", "1"));

        assertContains(output, "PLACE ORDER");
        assertContains(output, "Added: 2 x Margherita");
        assertContains(output, "ORDER PLACED SUCCESSFULLY");
        assertContains(output, "Order Type: STANDARD");
        assertContains(output, "Total: 50.00 NIS");
        assertEquals(1, orderService.findAllOrders().size());
    }

    @Test
    void customerPlacesExpressOrder() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus", "2"));

        assertContains(output, "Order Type: EXPRESS");
    }

    @Test
    void customerPlacesScheduledOrder() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus",
                "3", futureTime(), "5"));

        assertContains(output, "Order Type: SCHEDULED");
        assertContains(output, "Scheduled For:");
    }

    @Test
    void scheduledOrderWithBadDateFormatIsRejected() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus",
                "3", "tomorrow"));

        assertContains(output, "Invalid date/time format");
        assertTrue(orderService.findAllOrders().isEmpty());
    }

    @Test
    void scheduledOrderInThePastIsRejected() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus",
                "3", pastTime()));

        assertContains(output,
                "Order rejected: Scheduled time must be in the future");
    }

    @Test
    void invalidOrderTypeIsRejected() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus", "9"));

        assertContains(output, "Invalid order type");
        assertTrue(orderService.findAllOrders().isEmpty());
    }

    @Test
    void customerCanBackOutAtOrderType() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Nablus", "0"));

        assertFalse(output.contains("ORDER PLACED SUCCESSFULLY"));
        assertTrue(orderService.findAllOrders().isEmpty());
    }

    @Test
    void orderBelowMinimumIsRejected() {

        String output = run(customerScript(
                "4", "1", "1", "1", "0", "Rafidia", "Nablus", "1"));

        assertContains(output,
                "Order rejected: Order is below the minimum order value");
    }

    @Test
    void orderOutsideDeliveryZoneIsRejected() {

        String output = run(customerScript(
                "4", "1", "1", "2", "0", "Rafidia", "Ramallah", "1"));

        assertContains(output,
                "Order rejected: Address is outside the delivery zone");
    }

    @Test
    void invalidRestaurantNumberWhenOrdering() {

        String output = run(customerScript("4", "99"));

        assertContains(output, "Invalid restaurant number.");
    }

    @Test
    void customerCanGoBackFromRestaurantSelection() {

        String output = run(customerScript("4", "0"));

        assertContains(output, "PLACE ORDER");
        assertTrue(orderService.findAllOrders().isEmpty());
    }

    @Test
    void restaurantWithoutAvailableItemsCannotBeOrderedFrom() {

        String output = run(customerScript("4", "2"));

        assertContains(output, "This restaurant has no available items.");
    }

    @Test
    void invalidItemAndQuantityAreHandled() {

        String output = run(customerScript(
                "4", "1", "99", "1", "0", "0"));

        assertContains(output, "Invalid menu item number.");
        assertContains(output, "Quantity must be greater than zero.");
        assertContains(output, "Cannot place an empty order.");
    }

    @Test
    void noOpenRestaurantsWhenOrdering() {

        RestaurantService empty =
                new RestaurantService(new InMemoryRestaurantRepository());

        String output = execute(
                in(customerScript("4")),
                empty, orderService, driverService, paymentService);

        assertContains(output, "No open restaurants available.");
    }

    // ==========================================
    // CUSTOMER: VIEW AND CANCEL ORDERS
    // ==========================================

    @Test
    void customerWithoutOrdersSeesEmptyHistory() {

        String output = run(customerScript("5"));

        assertContains(output, "MY ORDERS");
        assertContains(output, "You have not placed any orders yet.");
    }

    @Test
    void customerSeesOwnOrdersOnly() {

        Order mine = seedOrder(lana);
        Order theirs = seedOrder(sara);

        String output = run(customerScript("5"));

        assertContains(output, mine.getId());
        assertContains(output, "2 x Margherita");
        assertContains(output, "Assigned Driver: Not assigned");
        assertContains(output, "Payment Status: UNPAID");
        assertFalse(output.contains(theirs.getId()));
    }

    @Test
    void customerSeesAssignedDriverInHistory() {

        Order mine = seedOrder(lana);
        driverService.assignDriver(mine);

        String output = run(customerScript("5"));

        assertContains(output, "Assigned Driver: Omar");
    }

    @Test
    void customerCancelsPendingOrder() {

        Order mine = seedOrder(lana);

        String output = run(customerScript("6", mine.getId()));

        assertContains(output, "Order cancelled successfully!");
        assertEquals(OrderStatus.CANCELLED,
                orderRepository.findById(mine.getId()).getStatus());
    }

    @Test
    void cancellingReleasesAssignedDriver() {

        Order mine = seedOrder(lana);
        driverService.assignDriver(mine);
        assertFalse(mine.getAssignedDriver().isAvailable());

        String output = run(customerScript("6", mine.getId()));

        assertContains(output, "Assigned driver released successfully.");
        assertTrue(mine.getAssignedDriver().isAvailable());
    }

    @Test
    void customerCannotCancelSomeoneElsesOrder() {

        Order theirs = seedOrder(sara);

        String output = run(customerScript("6", theirs.getId()));

        assertContains(output, "You cannot cancel this order.");
        assertEquals(OrderStatus.PENDING,
                orderRepository.findById(theirs.getId()).getStatus());
    }

    @Test
    void cancellingUnknownOrderIsHandled() {

        String output = run(customerScript("6", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    @Test
    void cancellingWithBlankIdIsHandled() {

        String output = run(customerScript("6", ""));

        assertContains(output, "Order ID cannot be empty.");
    }

    @Test
    void orderInPreparationCannotBeCancelled() {

        Order mine = seedOrder(lana);
        mine.setStatus(OrderStatus.PREPARING);

        String output = run(customerScript("6", mine.getId()));

        assertContains(output,
                "Cancellation failed: Order can no longer be cancelled");
    }

    // ==========================================
    // MANAGER: DRIVERS
    // ==========================================

    @Test
    void managerSeesAvailableDrivers() {

        String output = run(managerScript("4"));

        assertContains(output, "AVAILABLE DRIVERS");
        assertContains(output, "D1");
        assertContains(output, "Omar");
        assertContains(output, "Type: BICYCLE");
        assertContains(output, "Type: CAR");
    }

    @Test
    void managerSeesMessageWhenNoDriversAreAvailable() {

        DriverService noDrivers = new DriverService(
                new DriverRepository(), new NearestDriverStrategy());

        String output = execute(
                in(managerScript("4")),
                restaurantService, orderService, noDrivers, paymentService);

        assertContains(output, "No available drivers.");
    }

    @Test
    void managerAssignsNearestDriver() {

        Order order = seedOrder(lana);

        String output = run(managerScript("5", order.getId()));

        assertContains(output, "Driver assigned successfully!");
        assertContains(output, "Driver Name: Omar");
        assertNotNull(orderRepository
                .findById(order.getId()).getAssignedDriver());
    }

    @Test
    void assigningDriverToUnknownOrderIsHandled() {

        String output = run(managerScript("5", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    @Test
    void assigningSecondDriverIsRejected() {

        Order order = seedOrder(lana);
        driverService.assignDriver(order);

        String output = run(managerScript("5", order.getId()));

        assertContains(output,
                "Driver assignment failed: Order already has an assigned driver");
    }

    @Test
    void assigningDriverWhenNoneAvailableFails() {

        Order order = seedOrder(lana);

        DriverService noDrivers = new DriverService(
                new DriverRepository(), new NearestDriverStrategy());

        String output = execute(
                in(managerScript("5", order.getId())),
                restaurantService, orderService, noDrivers, paymentService);

        assertContains(output,
                "Driver assignment failed: No available drivers found");
    }

    @Test
    void managerChangesDriverStrategy() {

        String output = run(managerScript(
                "6", "1", "6", "2", "6", "3", "6", "0"));

        assertContains(output, "Strategy changed to Nearest Driver.");
        assertContains(output, "Strategy changed to Fastest Driver.");
        assertContains(output, "Invalid strategy selection.");
    }

    // ==========================================
    // MANAGER: ORDER STATUS
    // ==========================================

    @Test
    void managerMovesOrderThroughWholeLifecycle() {

        Order order = seedOrder(lana);
        String id = order.getId();

        String output = run(managerScript(
                "7", id, "1",
                "7", id, "2",
                "7", id, "3",
                "7", id, "4",
                "7", id, "5"));

        assertContains(output, "Order status updated to: CONFIRMED");
        assertContains(output, "Order status updated to: PREPARING");
        assertContains(output, "Order status updated to: READY");
        assertContains(output, "Order status updated to: OUT_FOR_DELIVERY");
        assertContains(output, "Order status updated to: DELIVERED");
        assertEquals(OrderStatus.DELIVERED,
                orderRepository.findById(id).getStatus());
    }

    @Test
    void deliveringOrderReleasesDriver() {

        Order order = seedOrder(lana);
        driverService.assignDriver(order);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        String output = run(managerScript("7", order.getId(), "5"));

        assertContains(output, "Order status updated to: DELIVERED");
        assertContains(output, "Assigned driver is now available.");
        assertTrue(order.getAssignedDriver().isAvailable());
    }

    @Test
    void invalidStatusTransitionIsRejected() {

        Order order = seedOrder(lana);

        String output = run(managerScript("7", order.getId(), "5"));

        assertContains(output, "Status update failed: Invalid order status transition");
    }

    @Test
    void invalidStatusSelectionAndBackAreHandled() {

        Order order = seedOrder(lana);

        String output = run(managerScript(
                "7", order.getId(), "9",
                "7", order.getId(), "0"));

        assertContains(output, "Invalid status selection.");
        assertEquals(OrderStatus.PENDING,
                orderRepository.findById(order.getId()).getStatus());
    }

    @Test
    void statusUpdateForUnknownOrderIsHandled() {

        String output = run(managerScript("7", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    // ==========================================
    // MANAGER: DELIVERY FEE
    // ==========================================

    @Test
    void managerCalculatesDeliveryFee() {

        Order order = seedOrder(lana);

        String output = run(managerScript("8", order.getId(), "10"));

        assertContains(output, "Delivery Distance: 10.00 km");
        assertContains(output, "Delivery Fee: 25.00 NIS");
        assertContains(output, "Final Total: 75.00 NIS");
        assertContains(output, "Delivery fee saved successfully.");
    }

    @Test
    void negativeDeliveryDistanceIsRejected() {

        Order order = seedOrder(lana);

        String output = run(managerScript("8", order.getId(), "-1"));

        assertContains(output, "Distance must be finite and non-negative.");
    }

    @Test
    void nonNumericDeliveryDistanceIsRejected() {

        Order order = seedOrder(lana);

        String output = run(managerScript("8", order.getId(), "abc"));

        assertContains(output, "Delivery fee calculation failed:");
    }

    @Test
    void deliveryFeeForUnknownOrderIsHandled() {

        String output = run(managerScript("8", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    @Test
    void deliveryFeeCannotChangeForClosedOrder() {

        Order order = seedOrder(lana);
        orderService.cancelOrder(order.getId());

        String output = run(managerScript("8", order.getId()));

        assertContains(output,
                "Cannot change delivery fee for a closed order.");
    }

    @Test
    void deliveryFeeCannotChangeAfterPayment() {

        Order order = seedOrder(lana);
        order.setPaymentStatus(PaymentStatus.PAID);

        String output = run(managerScript("8", order.getId()));

        assertContains(output, "Cannot change delivery fee after payment.");
    }

    // ==========================================
    // MANAGER: PRICING STRATEGY
    // ==========================================

    @Test
    void managerChangesPricingStrategies() {

        Order order = seedOrder(lana);
        String id = order.getId();

        String output = run(managerScript(
                "9", id, "2",
                "9", id, "3",
                "9", id, "4",
                "9", id, "1"));

        assertContains(output, "Pricing strategy updated successfully.");
        assertInstanceOf(NormalPricingStrategy.class,
                orderRepository.findById(id).getPricingStrategy());
    }

    @Test
    void eachPricingStrategyIsApplied() {

        Order express = seedOrder(lana);
        run(managerScript("9", express.getId(), "2"));
        assertInstanceOf(ExpressPricingStrategy.class,
                express.getPricingStrategy());

        Order peak = seedOrder(lana);
        run(managerScript("9", peak.getId(), "3"));
        assertInstanceOf(PeakHourPricingStrategy.class,
                peak.getPricingStrategy());

        Order promo = seedOrder(lana);
        run(managerScript("9", promo.getId(), "4"));
        assertInstanceOf(PromotionalPricingStrategy.class,
                promo.getPricingStrategy());
    }

    @Test
    void invalidPricingChoiceAndBackAreHandled() {

        Order order = seedOrder(lana);

        String output = run(managerScript(
                "9", order.getId(), "9",
                "9", order.getId(), "0"));

        assertContains(output, "Invalid pricing strategy.");
    }

    @Test
    void pricingForUnknownOrderIsHandled() {

        String output = run(managerScript("9", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    @Test
    void pricingCannotChangeForClosedOrder() {

        Order order = seedOrder(lana);
        orderService.cancelOrder(order.getId());

        String output = run(managerScript("9", order.getId()));

        assertContains(output, "Cannot change pricing for a closed order.");
    }

    @Test
    void pricingCannotChangeAfterPayment() {

        Order order = seedOrder(lana);
        order.setPaymentStatus(PaymentStatus.PAID);

        String output = run(managerScript("9", order.getId()));

        assertContains(output, "Cannot change pricing after payment.");
    }

    // ==========================================
    // MANAGER: CASH PAYMENT
    // ==========================================

    @Test
    void exactCashPaymentSucceeds() {

        Order order = seedOrder(lana);

        String output = run(managerScript("10", order.getId(), "50"));

        assertContains(output, "Amount Due: 50.00 NIS");
        assertContains(output, "Payment completed successfully!");
        assertEquals(PaymentStatus.PAID,
                orderRepository.findById(order.getId()).getPaymentStatus());
    }

    @Test
    void wrongCashAmountFails() {

        Order order = seedOrder(lana);

        String output = run(managerScript("10", order.getId(), "10"));

        assertContains(output, "Payment failed: Incorrect payment amount.");
        assertContains(output, "Payment Status: FAILED");
    }

    @Test
    void negativeCashAmountIsRejected() {

        Order order = seedOrder(lana);

        String output = run(managerScript("10", order.getId(), "-5"));

        assertContains(output, "Payment processing failed:");
    }

    @Test
    void nonNumericCashAmountIsRejected() {

        Order order = seedOrder(lana);

        String output = run(managerScript("10", order.getId(), "abc"));

        assertContains(output, "Payment processing failed:");
    }

    @Test
    void paymentForUnknownOrderIsHandled() {

        String output = run(managerScript("10", "ORD-UNKNOWN"));

        assertContains(output, "Order not found.");
    }

    @Test
    void cancelledOrderCannotBePaid() {

        Order order = seedOrder(lana);
        orderService.cancelOrder(order.getId());

        String output = run(managerScript("10", order.getId()));

        assertContains(output,
                "Cannot process payment for a cancelled order.");
    }

    @Test
    void paidOrderCannotBePaidTwice() {

        Order order = seedOrder(lana);
        order.setPaymentStatus(PaymentStatus.PAID);

        String output = run(managerScript("10", order.getId()));

        assertContains(output, "This order has already been paid.");
    }

    // ==========================================
    // MENUS WHEN SERVICES ARE NOT CONNECTED
    // ==========================================

    @Test
    void customerOptionsAreUnavailableWithoutOrderService() {

        String output = execute(
                in(customerScript("4", "5", "6")),
                restaurantService, null, null, null);

        assertContains(output, "Ordering is unavailable.");
        assertContains(output, "Order history is unavailable.");
        assertContains(output, "Cancellation is unavailable.");
    }

    @Test
    void managerOptionsAreUnavailableWithoutServices() {

        String output = execute(
                in(managerScript("4", "5", "6", "7", "8", "9", "10")),
                restaurantService, null, null, null);

        assertContains(output, "Driver management is unavailable.");
        assertContains(output, "Driver assignment is unavailable.");
        assertContains(output, "Order management is unavailable.");
        assertContains(output, "Delivery fee management is unavailable.");
        assertContains(output, "Pricing management is unavailable.");
        assertContains(output, "Payment processing is unavailable.");
    }

    // ==========================================
    // INPUT ENDING IN THE MIDDLE OF A FLOW
    // ==========================================

    @Test
    void customerFlowSurvivesInputEndingAtAnyPoint() {

        Order mine = seedOrder(lana);

        List<String> lines = script(
                "1", "lana", "1234",
                "4", "1", "1", "2", "0", "Rafidia", "Nablus", "3",
                futureTime(),
                "5",
                "6", mine.getId());

        for (int i = 0; i <= lines.size(); i++) {
            String input = in(lines.subList(0, i));
            assertDoesNotThrow(() -> execute(
                    input, restaurantService, orderService,
                    driverService, paymentService));
        }
    }

    @Test
    void managerFlowSurvivesInputEndingAtAnyPoint() {

        Order order = seedOrder(lana);
        String id = order.getId();

        List<String> lines = script(
                "1", "admin", "admin123",
                "4",
                "5", id,
                "6", "1",
                "7", id, "1",
                "8", id, "10",
                "9", id, "2",
                "10", id, "50");

        for (int i = 0; i <= lines.size(); i++) {
            String input = in(lines.subList(0, i));
            assertDoesNotThrow(() -> execute(
                    input, restaurantService, orderService,
                    driverService, paymentService));
        }
    }
}