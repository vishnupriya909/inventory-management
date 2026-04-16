-- ============================================================
-- Inventory Management System — Database Initialization
-- Single shared MySQL database with logical separation
-- ============================================================

CREATE DATABASE IF NOT EXISTS inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventory_db;

-- Each service owns its own tables, prefixed by domain:
--   users_*          → user-service
--   customers_*      → customer-service
--   vendors_*        → vendor-service
--   inventory_*      → inventory-service
--   notifications_*  → notification-service

-- Tables will be created by each service via Spring JPA / Flyway on startup.
-- This script only ensures the database and user exist.

GRANT ALL PRIVILEGES ON inventory_db.* TO 'inventory_user'@'%';
FLUSH PRIVILEGES;
