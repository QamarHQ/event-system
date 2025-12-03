-- Event Inventory Management System - Database Schema
-- SQLite Database Schema

-- Enable foreign key constraints
PRAGMA foreign_keys = ON;

-- ============================================================================
-- TABLE: users
-- Stores user accounts (customers and organizers)
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('CUSTOMER', 'ORGANIZER', 'ADMIN')),
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

-- ============================================================================
-- TABLE: events
-- Stores event information
-- ============================================================================
CREATE TABLE IF NOT EXISTS events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    organizer_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    category TEXT,
    event_date TEXT NOT NULL,
    location_name TEXT,
    latitude REAL,
    longitude REAL,
    is_active INTEGER NOT NULL DEFAULT 1,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_events_organizer ON events(organizer_id);
CREATE INDEX IF NOT EXISTS idx_events_date ON events(event_date);
CREATE INDEX IF NOT EXISTS idx_events_category ON events(category);
CREATE INDEX IF NOT EXISTS idx_events_active ON events(is_active);

-- ============================================================================
-- TABLE: ticket_types
-- Stores ticket type information for each event
-- ============================================================================
CREATE TABLE IF NOT EXISTS ticket_types (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    price REAL NOT NULL,
    capacity INTEGER NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_ticket_types_event ON ticket_types(event_id);

-- ============================================================================
-- TABLE: purchases
-- Stores purchase transactions
-- ============================================================================
CREATE TABLE IF NOT EXISTS purchases (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    event_id INTEGER NOT NULL,
    ticket_type_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    total_price REAL NOT NULL,
    purchase_time TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status TEXT NOT NULL DEFAULT 'CONFIRMED',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (ticket_type_id) REFERENCES ticket_types(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_purchases_user ON purchases(user_id);
CREATE INDEX IF NOT EXISTS idx_purchases_event ON purchases(event_id);
CREATE INDEX IF NOT EXISTS idx_purchases_time ON purchases(purchase_time);

-- ============================================================================
-- TABLE: favorites
-- Stores customer-saved events
-- ============================================================================
CREATE TABLE IF NOT EXISTS favorites (
    user_id INTEGER NOT NULL,
    event_id INTEGER NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, event_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_favorites_user ON favorites(user_id);
CREATE INDEX IF NOT EXISTS idx_favorites_event ON favorites(event_id);

-- ============================================================================
-- SEED DATA
-- Initial test data for development
-- ============================================================================

-- Insert organizer user (password: "organizer123" hashed with BCrypt)
INSERT OR IGNORE INTO users (id, full_name, email, username, password_hash, role)
VALUES (1, 'John Organizer', 'organizer@events.com', 'organizer',
        '$2a$10$7viwV2VTOZqlPlfKfipstuD0escbGQ51adRjDS7exKeBZKbxdULFy', 'ORGANIZER');

-- Insert customer user (password: "customer123" hashed with BCrypt)
INSERT OR IGNORE INTO users (id, full_name, email, username, password_hash, role)
VALUES (2, 'Jane Customer', 'customer@events.com', 'customer',
        '$2a$10$2eDyZtwCtbPMBw8w4KX/b.0NQY5cm8G3ZpD27a2gO.1RtCoXcAhka', 'CUSTOMER');

-- Insert additional customer for testing
INSERT OR IGNORE INTO users (id, full_name, email, username, password_hash, role)
VALUES (3, 'Bob Smith', 'bob@example.com', 'bobsmith',
        '$2a$10$2eDyZtwCtbPMBw8w4KX/b.0NQY5cm8G3ZpD27a2gO.1RtCoXcAhka', 'CUSTOMER');

-- Insert sample events
INSERT OR IGNORE INTO events (id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, is_active)
VALUES (1, 1, 'Summer Music Festival', 'A three-day outdoor music festival featuring top artists from around the world', 
        'Music', '2024-07-15T18:00:00', 'Central Park Amphitheater', 40.7829, -73.9654, 1);

INSERT OR IGNORE INTO events (id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, is_active)
VALUES (2, 1, 'Tech Conference 2024', 'Annual technology conference showcasing the latest innovations in AI and cloud computing',
        'Technology', '2024-09-20T09:00:00', 'Convention Center Downtown', 40.7589, -73.9851, 1);

INSERT OR IGNORE INTO events (id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, is_active)
VALUES (3, 1, 'Food & Wine Expo', 'Gourmet food tastings and wine pairings from local and international chefs',
        'Food', '2024-10-05T17:00:00', 'Waterfront Exhibition Hall', 40.7061, -74.0087, 1);

-- Insert ticket types for Summer Music Festival
INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (1, 1, 'VIP', 299.99, 100);

INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (2, 1, 'General Admission', 99.99, 500);

-- Insert ticket types for Tech Conference
INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (3, 2, 'Premium Pass', 599.99, 50);

INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (4, 2, 'Standard Pass', 299.99, 200);

-- Insert ticket types for Food & Wine Expo
INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (5, 3, 'Tasting Package', 149.99, 150);

INSERT OR IGNORE INTO ticket_types (id, event_id, name, price, capacity)
VALUES (6, 3, 'General Entry', 49.99, 300);

-- Insert sample purchases
INSERT OR IGNORE INTO purchases (id, user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status)
VALUES (1, 2, 1, 2, 2, 199.98, '2024-06-01T10:30:00', 'CONFIRMED');

INSERT OR IGNORE INTO purchases (id, user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status)
VALUES (2, 2, 2, 4, 1, 299.99, '2024-06-15T14:20:00', 'CONFIRMED');

INSERT OR IGNORE INTO purchases (id, user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status)
VALUES (3, 3, 1, 1, 1, 299.99, '2024-06-10T16:45:00', 'CONFIRMED');

-- Insert sample favorites
INSERT OR IGNORE INTO favorites (user_id, event_id, created_at)
VALUES (2, 1, '2024-05-25T08:00:00');

INSERT OR IGNORE INTO favorites (user_id, event_id, created_at)
VALUES (2, 3, '2024-05-28T12:00:00');

INSERT OR IGNORE INTO favorites (user_id, event_id, created_at)
VALUES (3, 2, '2024-06-01T09:30:00');
