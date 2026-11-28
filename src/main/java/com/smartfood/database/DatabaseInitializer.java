package com.smartfood.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes and updates the SQLite database schema.
 *
 * Sprint 1: Users, restaurants, and menu items.
 * Sprint 2: Orders and order items.
 * Sprint 3: Drivers and driver assignments.
 * Sprint 4: Delivery fees, pricing strategies, and payments.
 *
 * Existing tables and records are preserved.
 */
public class DatabaseInitializer {

    private final DatabaseManager databaseManager;

    /**
     * Creates an initializer that uses the given database manager.
     *
     * @param databaseManager provides connections to the database
     */
    public DatabaseInitializer(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Creates all missing tables and columns without deleting existing data.
     *
     * @throws SQLException if a database error occurs
     */
    public void initialize() throws SQLException {

        // ==========================================
        // SPRINT 1 - USERS
        // ==========================================

        String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL
                        CHECK (role IN ('CUSTOMER', 'MANAGER'))
                )
                """;

        // ==========================================
        // SPRINT 1 - RESTAURANTS
        // ==========================================

        String createRestaurantsTable = """
                CREATE TABLE IF NOT EXISTS restaurants (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,

                    is_open INTEGER NOT NULL DEFAULT 1
                        CHECK (is_open IN (0, 1)),

                    delivery_zone TEXT NOT NULL DEFAULT '',

                    minimum_order REAL NOT NULL DEFAULT 0
                        CHECK (minimum_order >= 0)
                )
                """;

        // ==========================================
        // SPRINT 1 - MENU ITEMS
        // ==========================================

        String createMenuItemsTable = """
                CREATE TABLE IF NOT EXISTS menu_items (
                    id INTEGER PRIMARY KEY,

                    restaurant_id INTEGER NOT NULL,

                    name TEXT NOT NULL,

                    price REAL NOT NULL
                        CHECK (price >= 0),

                    available INTEGER NOT NULL DEFAULT 1
                        CHECK (available IN (0, 1)),

                    FOREIGN KEY (restaurant_id)
                        REFERENCES restaurants(id)
                )
                """;

        // ==========================================
        // SPRINT 3 - DRIVERS
        // ==========================================

        String createDriversTable = """
                CREATE TABLE IF NOT EXISTS drivers (
                    id TEXT PRIMARY KEY,

                    name TEXT NOT NULL,

                    available INTEGER NOT NULL DEFAULT 1
                        CHECK (available IN (0, 1)),

                    distance REAL NOT NULL
                        CHECK (distance >= 0),

                    estimated_time INTEGER NOT NULL
                        CHECK (estimated_time >= 0)
                )
                """;

        // ==========================================
        // SPRINT 2, 3, 4 - ORDERS
        // ==========================================

        String createOrdersTable = """
                CREATE TABLE IF NOT EXISTS orders (
                    id TEXT PRIMARY KEY,

                    customer_username TEXT NOT NULL,

                    restaurant_id INTEGER NOT NULL,

                    delivery_address TEXT NOT NULL,

                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK (
                            status IN (
                                'PENDING',
                                'CONFIRMED',
                                'PREPARING',
                                'READY',
                                'OUT_FOR_DELIVERY',
                                'DELIVERED',
                                'CANCELLED'
                            )
                        ),

                    total REAL NOT NULL
                        CHECK (total >= 0),

                    assigned_driver_id TEXT,

                    delivery_distance_km REAL NOT NULL DEFAULT 0
                        CHECK (delivery_distance_km >= 0),

                    delivery_fee REAL NOT NULL DEFAULT 0
                        CHECK (delivery_fee >= 0),

                    pricing_strategy TEXT NOT NULL DEFAULT 'NORMAL'
                        CHECK (
                            pricing_strategy IN (
                                'NORMAL',
                                'EXPRESS',
                                'PEAK_HOUR',
                                'PROMOTIONAL'
                            )
                        ),

                    payment_status TEXT NOT NULL DEFAULT 'UNPAID'
                        CHECK (
                            payment_status IN (
                                'UNPAID',
                                'PAID',
                                'FAILED'
                            )
                        ),

                    FOREIGN KEY (customer_username)
                        REFERENCES users(username),

                    FOREIGN KEY (restaurant_id)
                        REFERENCES restaurants(id),

                    FOREIGN KEY (assigned_driver_id)
                        REFERENCES drivers(id)
                )
                """;

        // ==========================================
        // SPRINT 2 - ORDER ITEMS
        // ==========================================

        String createOrderItemsTable = """
                CREATE TABLE IF NOT EXISTS order_items (
                    id INTEGER PRIMARY KEY,

                    order_id TEXT NOT NULL,

                    menu_item_id INTEGER NOT NULL,

                    quantity INTEGER NOT NULL
                        CHECK (quantity > 0),

                    unit_price REAL NOT NULL
                        CHECK (unit_price >= 0),

                    FOREIGN KEY (order_id)
                        REFERENCES orders(id),

                    FOREIGN KEY (menu_item_id)
                        REFERENCES menu_items(id)
                )
                """;

        // ==========================================
        // EXECUTE TABLE CREATION
        // ==========================================

        try (
                Connection connection = databaseManager.getConnection();
                Statement statement = connection.createStatement()
        ) {

            // Sprint 1
            statement.execute(createUsersTable);
            statement.execute(createRestaurantsTable);
            statement.execute(createMenuItemsTable);

            // Sprint 3
            statement.execute(createDriversTable);

            // Sprint 2 and Sprint 4
            statement.execute(createOrdersTable);
            statement.execute(createOrderItemsTable);

            // ==========================================
            // DATABASE MIGRATIONS
            // ==========================================

            // Sprint 3: Assigned driver
            addColumnIfMissing(connection, "orders", "assigned_driver_id",
                    """
                    ALTER TABLE orders
                    ADD COLUMN assigned_driver_id TEXT
                    REFERENCES drivers(id)
                    """);

            // Sprint 4: Delivery distance
            addColumnIfMissing(connection, "orders", "delivery_distance_km",
                    """
                    ALTER TABLE orders
                    ADD COLUMN delivery_distance_km REAL NOT NULL DEFAULT 0
                    CHECK (delivery_distance_km >= 0)
                    """);

            // Sprint 4: Delivery fee
            addColumnIfMissing(connection, "orders", "delivery_fee",
                    """
                    ALTER TABLE orders
                    ADD COLUMN delivery_fee REAL NOT NULL DEFAULT 0
                    CHECK (delivery_fee >= 0)
                    """);

            // Sprint 4: Pricing strategy
            addColumnIfMissing(connection, "orders", "pricing_strategy",
                    """
                    ALTER TABLE orders
                    ADD COLUMN pricing_strategy TEXT NOT NULL DEFAULT 'NORMAL'
                    CHECK (
                        pricing_strategy IN (
                            'NORMAL',
                            'EXPRESS',
                            'PEAK_HOUR',
                            'PROMOTIONAL'
                        )
                    )
                    """);

            // Sprint 5: order/driver polymorphic data
            addColumnIfMissing(connection, "orders", "order_type",
                    "ALTER TABLE orders ADD COLUMN order_type TEXT NOT NULL DEFAULT 'STANDARD'");
            addColumnIfMissing(connection, "orders", "scheduled_for",
                    "ALTER TABLE orders ADD COLUMN scheduled_for TEXT");
            addColumnIfMissing(connection, "drivers", "driver_type",
                    "ALTER TABLE drivers ADD COLUMN driver_type TEXT NOT NULL DEFAULT 'GENERAL'");
            addColumnIfMissing(connection, "drivers", "remaining_range_km",
                    "ALTER TABLE drivers ADD COLUMN remaining_range_km REAL NOT NULL DEFAULT 0");

            // Sprint 4: Payment status
            addColumnIfMissing(connection, "orders", "payment_status",
                    """
                    ALTER TABLE orders
                    ADD COLUMN payment_status TEXT NOT NULL DEFAULT 'UNPAID'
                    CHECK (
                        payment_status IN (
                            'UNPAID',
                            'PAID',
                            'FAILED'
                        )
                    )
                    """);
        }
    }

    // =====================================================
    // HELPER METHODS
    // =====================================================

    /**
     * Runs an ALTER TABLE statement only if the column does not exist yet.
     *
     * This allows older Sprint 2 and Sprint 3 databases
     * to be upgraded without deleting existing orders.
     * The SQL is a fixed statement written in this class, so no
     * user input is ever concatenated into it.
     *
     * @param connection active database connection
     * @param tableName  table that should contain the column
     * @param columnName column to check
     * @param alterSql   complete ALTER TABLE statement that adds the column
     * @throws SQLException if the database operation fails
     */
    private void addColumnIfMissing(
            Connection connection,
            String tableName,
            String columnName,
            String alterSql
    ) throws SQLException {

        if (columnExists(connection, tableName, columnName)) {
            return;
        }

        try (Statement statement = connection.createStatement()) {
            statement.execute(alterSql);
        }
    }

    /**
     * Checks whether a table already has a column, using a
     * parameterized query (no string concatenation).
     *
     * @param connection active database connection
     * @param tableName  table to inspect
     * @param columnName column to look for
     * @return true if the column exists
     * @throws SQLException if the database operation fails
     */
    private boolean columnExists(
            Connection connection,
            String tableName,
            String columnName
    ) throws SQLException {

        String checkSql =
                "SELECT 1 FROM pragma_table_info(?) WHERE name = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(checkSql)) {

            statement.setString(1, tableName);
            statement.setString(2, columnName);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}