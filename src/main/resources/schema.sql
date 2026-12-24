PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    phone TEXT,
    address TEXT,
    role TEXT NOT NULL,
    donor_type TEXT,
    preferred_channel TEXT NOT NULL,
    active INTEGER NOT NULL DEFAULT 1,
    password_hash TEXT
);

CREATE TABLE IF NOT EXISTS food_categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    is_system INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS storage_types (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    is_system INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS donation_statuses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    is_system INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS donations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    donor_id INTEGER NOT NULL REFERENCES users(id),
    type TEXT NOT NULL,
    status_id INTEGER NOT NULL REFERENCES donation_statuses(id),
    created_at TEXT NOT NULL,
    rejection_reason TEXT,
    expiry TEXT,
    food_name TEXT,
    quantity REAL,
    unit TEXT,
    category_id INTEGER REFERENCES food_categories(id),
    storage_type_id INTEGER REFERENCES storage_types(id),
    pickup_start TEXT,
    pickup_end TEXT,
    pickup_address TEXT,
    amount TEXT,
    add_ons TEXT
);

-- Phase 2. Ids are INTEGER, dates and times are ISO text, enums are stored by name, booleans are 0/1.

-- VOL-1: one row per user whose role is VOLUNTEER. skills holds comma-separated Skill names
CREATE TABLE IF NOT EXISTS volunteer_profiles (
    user_id INTEGER PRIMARY KEY REFERENCES users(id),
    skills TEXT NOT NULL DEFAULT '',
    availability TEXT NOT NULL DEFAULT ''
);

-- VOL-2: task is a TaskType, status an AssignmentStatus
CREATE TABLE IF NOT EXISTS assignments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    volunteer_id INTEGER NOT NULL REFERENCES users(id),
    donation_id INTEGER NOT NULL REFERENCES donations(id),
    task TEXT NOT NULL,
    status TEXT NOT NULL,
    assigned_at TEXT NOT NULL
);

-- VOL-3
CREATE TABLE IF NOT EXISTS volunteer_hours (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    volunteer_id INTEGER NOT NULL REFERENCES users(id),
    work_date TEXT NOT NULL,
    hours REAL NOT NULL,
    description TEXT
);

-- BEN-1, BEN-2: type is a BeneficiaryType, priority_level 1 (lowest) to 5 (highest)
CREATE TABLE IF NOT EXISTS beneficiaries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    type TEXT NOT NULL,
    address TEXT,
    contact TEXT,
    family_size INTEGER NOT NULL DEFAULT 1,
    priority_level INTEGER NOT NULL DEFAULT 3,
    needs TEXT
);

-- BEN-3
CREATE TABLE IF NOT EXISTS distributions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    donation_id INTEGER NOT NULL REFERENCES donations(id),
    beneficiary_id INTEGER NOT NULL REFERENCES beneficiaries(id),
    quantity REAL NOT NULL,
    distributed_on TEXT NOT NULL,
    notes TEXT
);

-- EVT-1: type is a CharityEventType, capacity 0 means unlimited
CREATE TABLE IF NOT EXISTS charity_events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    type TEXT NOT NULL,
    starts_at TEXT NOT NULL,
    location TEXT,
    capacity INTEGER NOT NULL DEFAULT 0,
    description TEXT,
    cancelled INTEGER NOT NULL DEFAULT 0
);

-- EVT-2, EVT-4: one registration (ticket) per user per event
CREATE TABLE IF NOT EXISTS event_registrations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id INTEGER NOT NULL REFERENCES charity_events(id),
    user_id INTEGER NOT NULL REFERENCES users(id),
    ticket_number TEXT NOT NULL UNIQUE,
    registered_at TEXT NOT NULL,
    attended INTEGER NOT NULL DEFAULT 0,
    UNIQUE (event_id, user_id)
);

-- PAY-1: method is a PaymentMethod, amount is decimal text like donations.amount
CREATE TABLE IF NOT EXISTS payments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    donation_id INTEGER NOT NULL REFERENCES donations(id),
    method TEXT NOT NULL,
    amount TEXT NOT NULL,
    reference TEXT,
    paid_at TEXT NOT NULL,
    successful INTEGER NOT NULL
);

-- Command pattern audit log
CREATE TABLE IF NOT EXISTS command_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    description TEXT NOT NULL,
    executed_at TEXT NOT NULL
);

-- Notifications sent through the in-app channel.
CREATE TABLE IF NOT EXISTS inbox_messages (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    recipient_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    subject TEXT NOT NULL,
    body TEXT NOT NULL,
    sent_at TEXT NOT NULL,
    is_read INTEGER NOT NULL DEFAULT 0 CHECK (is_read IN (0, 1))
);

CREATE INDEX IF NOT EXISTS inbox_messages_by_recipient
    ON inbox_messages (recipient_id, id);
