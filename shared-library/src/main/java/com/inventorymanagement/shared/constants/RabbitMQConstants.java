package com.inventorymanagement.shared.constants;

/**
 * Central registry of all RabbitMQ exchanges, queues, and routing keys.
 * Import this in both publishers and consumers to ensure consistency.
 */
public final class RabbitMQConstants {

    private RabbitMQConstants() {}

    // ─────────────────────────────────────────────────────────
    // Exchanges (topic exchange for flexible routing)
    // ─────────────────────────────────────────────────────────

    public static final String USER_EXCHANGE          = "user.exchange";
    public static final String CUSTOMER_EXCHANGE      = "customer.exchange";
    public static final String VENDOR_EXCHANGE        = "vendor.exchange";
    public static final String INVENTORY_EXCHANGE     = "inventory.exchange";
    public static final String NOTIFICATION_EXCHANGE  = "notification.exchange";

    // ─────────────────────────────────────────────────────────
    // Queues
    // ─────────────────────────────────────────────────────────

    // User events
    public static final String USER_REGISTERED_QUEUE     = "user.registered.queue";
    public static final String USER_PASSWORD_RESET_QUEUE = "user.password.reset.queue";

    // Inventory events
    public static final String INVENTORY_LOW_STOCK_QUEUE  = "inventory.low.stock.queue";
    public static final String INVENTORY_OUT_STOCK_QUEUE  = "inventory.out.stock.queue";
    public static final String INVENTORY_RESTOCKED_QUEUE  = "inventory.restocked.queue";

    // Customer events
    public static final String CUSTOMER_CREATED_QUEUE    = "customer.created.queue";

    // Vendor events
    public static final String VENDOR_CREATED_QUEUE      = "vendor.created.queue";

    // ─────────────────────────────────────────────────────────
    // Routing Keys
    // ─────────────────────────────────────────────────────────

    public static final String USER_REGISTERED_KEY       = "user.registered";
    public static final String USER_PASSWORD_RESET_KEY   = "user.password.reset";

    public static final String INVENTORY_LOW_STOCK_KEY   = "inventory.low.stock";
    public static final String INVENTORY_OUT_STOCK_KEY   = "inventory.out.stock";
    public static final String INVENTORY_RESTOCKED_KEY   = "inventory.restocked";

    public static final String CUSTOMER_CREATED_KEY      = "customer.created";
    public static final String VENDOR_CREATED_KEY        = "vendor.created";
}
