-- HangOwler ticketing foundation.
-- A booking is never marked paid by the client. Only a verified provider callback
-- may move a payment attempt to succeeded and the booking to confirmed.
CREATE TABLE IF NOT EXISTS event_ticket_types (
  id TEXT PRIMARY KEY,
  event_id TEXT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  currency TEXT NOT NULL DEFAULT 'TZS' CHECK (currency IN ('TZS','USD')),
  unit_amount INTEGER NOT NULL CHECK (unit_amount >= 0),
  quantity_total INTEGER NOT NULL CHECK (quantity_total > 0),
  quantity_reserved INTEGER NOT NULL DEFAULT 0 CHECK (quantity_reserved >= 0),
  sales_start_at TEXT,
  sales_end_at TEXT,
  status TEXT NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','on_sale','paused','sold_out','closed')),
  created_by TEXT NOT NULL,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  CHECK (quantity_reserved <= quantity_total)
);
CREATE INDEX IF NOT EXISTS idx_event_ticket_types_event_status
  ON event_ticket_types(event_id, status);

CREATE TABLE IF NOT EXISTS event_bookings (
  id TEXT PRIMARY KEY,
  event_id TEXT NOT NULL REFERENCES events(id) ON DELETE RESTRICT,
  user_id TEXT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
  currency TEXT NOT NULL DEFAULT 'TZS' CHECK (currency IN ('TZS','USD')),
  subtotal_amount INTEGER NOT NULL CHECK (subtotal_amount >= 0),
  total_amount INTEGER NOT NULL CHECK (total_amount >= 0),
  status TEXT NOT NULL DEFAULT 'pending_payment'
    CHECK (status IN ('pending_payment','payment_processing','confirmed','expired','cancelled','payment_failed','refunded')),
  expires_at TEXT NOT NULL,
  confirmed_at TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_event_bookings_user_created
  ON event_bookings(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_event_bookings_event_status
  ON event_bookings(event_id, status, created_at);

CREATE TABLE IF NOT EXISTS event_booking_items (
  id TEXT PRIMARY KEY,
  booking_id TEXT NOT NULL REFERENCES event_bookings(id) ON DELETE CASCADE,
  ticket_type_id TEXT NOT NULL REFERENCES event_ticket_types(id) ON DELETE RESTRICT,
  ticket_name_snapshot TEXT NOT NULL,
  quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 10),
  unit_amount INTEGER NOT NULL CHECK (unit_amount >= 0),
  line_amount INTEGER NOT NULL CHECK (line_amount >= 0),
  created_at TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_event_booking_items_booking
  ON event_booking_items(booking_id);

CREATE TABLE IF NOT EXISTS event_payment_attempts (
  id TEXT PRIMARY KEY,
  booking_id TEXT NOT NULL REFERENCES event_bookings(id) ON DELETE RESTRICT,
  provider TEXT NOT NULL CHECK (provider IN ('mpesa','airtel_money','tigo_pesa')),
  status TEXT NOT NULL DEFAULT 'created'
    CHECK (status IN ('created','pending','succeeded','failed','cancelled','expired')),
  amount INTEGER NOT NULL CHECK (amount >= 0),
  currency TEXT NOT NULL DEFAULT 'TZS' CHECK (currency IN ('TZS','USD')),
  provider_reference TEXT,
  idempotency_key TEXT NOT NULL UNIQUE,
  provider_transaction_id TEXT,
  failure_code TEXT,
  failure_message TEXT NOT NULL DEFAULT '',
  verified_at TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_event_payment_provider_tx
  ON event_payment_attempts(provider, provider_transaction_id)
  WHERE provider_transaction_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_event_payment_booking_created
  ON event_payment_attempts(booking_id, created_at DESC);
