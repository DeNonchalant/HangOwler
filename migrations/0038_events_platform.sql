-- HangOwler Events platform: one table for every event regardless of where it came from.
-- Nothing here is demo data. Rows come from (a) the attributed public listings already stored in
-- public_discovery_events, (b) member submissions, (c) organiser submissions and (d) feeds registered
-- in event_sources and pulled by the scheduled sync. Backfilled rows are NOT marked verified.
CREATE TABLE IF NOT EXISTS event_sources (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  kind TEXT NOT NULL CHECK (kind IN ('ics','json')),
  url TEXT NOT NULL UNIQUE,
  enabled INTEGER NOT NULL DEFAULT 1,
  default_city TEXT NOT NULL DEFAULT '',
  default_category TEXT NOT NULL DEFAULT '',
  trusted INTEGER NOT NULL DEFAULT 0,
  last_synced_at TEXT,
  last_status TEXT NOT NULL DEFAULT 'never',
  last_error TEXT NOT NULL DEFAULT '',
  last_event_count INTEGER NOT NULL DEFAULT 0,
  consecutive_failures INTEGER NOT NULL DEFAULT 0,
  created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS events (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  cover_image_url TEXT NOT NULL DEFAULT '',
  starts_at TEXT NOT NULL,
  ends_at TEXT,
  time_label TEXT NOT NULL DEFAULT '',
  venue TEXT NOT NULL DEFAULT '',
  address TEXT NOT NULL DEFAULT '',
  city TEXT NOT NULL DEFAULT '',
  latitude REAL,
  longitude REAL,
  organizer_name TEXT NOT NULL DEFAULT '',
  organizer_url TEXT NOT NULL DEFAULT '',
  category TEXT NOT NULL DEFAULT 'other',
  ticket_url TEXT NOT NULL DEFAULT '',
  price_label TEXT NOT NULL DEFAULT '',
  source_type TEXT NOT NULL CHECK (source_type IN ('listing','feed','organizer','community')),
  source_id TEXT,
  source_name TEXT NOT NULL DEFAULT '',
  source_url TEXT NOT NULL DEFAULT '',
  external_id TEXT,
  status TEXT NOT NULL DEFAULT 'scheduled' CHECK (status IN ('scheduled','postponed','cancelled','completed','removed')),
  verification TEXT NOT NULL DEFAULT 'unverified' CHECK (verification IN ('unverified','verified','rejected')),
  fingerprint TEXT NOT NULL,
  content_hash TEXT NOT NULL DEFAULT '',
  submitted_by TEXT,
  verified_at TEXT,
  last_seen_at TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_events_source_external ON events(source_id, external_id) WHERE source_id IS NOT NULL AND external_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_events_fingerprint ON events(fingerprint);
CREATE INDEX IF NOT EXISTS idx_events_listing ON events(status, verification, starts_at);
CREATE INDEX IF NOT EXISTS idx_events_category ON events(category, starts_at);

-- Backfill the attributed public listings. They were read from public organiser/aggregator pages and have
-- not been confirmed by the organisers, so they stay "unverified" until someone verifies them.
INSERT OR IGNORE INTO events
  (id,title,description,starts_at,ends_at,time_label,venue,city,category,ticket_url,price_label,source_type,source_name,source_url,external_id,status,verification,fingerprint,content_hash,last_seen_at,created_at,updated_at)
SELECT id, title, '', starts_at, ends_at, time_label, venue, city,
  CASE
    WHEN lower(category) LIKE '%music%' THEN 'music'
    WHEN lower(category) LIKE '%sport%' THEN 'sports'
    WHEN lower(category) LIKE '%culture%' THEN 'cultural'
    WHEN lower(category) LIKE '%expo%' OR lower(category) LIKE '%business%' THEN 'business'
    WHEN lower(category) LIKE '%festival%' THEN 'festival'
    WHEN lower(category) LIKE '%art%' THEN 'arts'
    WHEN lower(category) LIKE '%food%' THEN 'food'
    WHEN lower(category) LIKE '%community%' OR lower(category) LIKE '%family%' THEN 'social'
    ELSE 'other'
  END,
  source_url, price_label, 'listing', source_name, source_url, id, 'scheduled', 'unverified',
  lower(substr(starts_at,1,10) || '|' || title || '|' || venue), '', verified_at, created_at, created_at
FROM public_discovery_events;

INSERT OR IGNORE INTO events
  (id,title,description,starts_at,venue,city,category,ticket_url,price_label,source_type,source_name,source_url,external_id,status,verification,fingerprint,content_hash,submitted_by,created_at,updated_at)
SELECT id, title, '', starts_at, venue, 'Tanzania', 'social', ticket_url, '', 'community', 'HangOwler community', ticket_url, id, 'scheduled', 'unverified',
  lower(substr(starts_at,1,10) || '|' || title || '|' || venue), '', created_by, created_at, created_at
FROM discovery_events;
