CREATE TABLE IF NOT EXISTS discovery_events (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL CHECK(length(title) BETWEEN 3 AND 120),
  venue TEXT NOT NULL CHECK(length(venue) BETWEEN 2 AND 180),
  starts_at TEXT NOT NULL,
  ticket_url TEXT NOT NULL UNIQUE,
  created_by TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  created_at TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_discovery_events_upcoming
  ON discovery_events(starts_at ASC);
