CREATE TABLE IF NOT EXISTS discovery_checkins (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  place_id TEXT NOT NULL,
  place_name TEXT NOT NULL CHECK(length(place_name) BETWEEN 1 AND 180),
  category TEXT NOT NULL CHECK(category IN ('nightlife','food','games','activities')),
  latitude REAL NOT NULL CHECK(latitude BETWEEN -90 AND 90),
  longitude REAL NOT NULL CHECK(longitude BETWEEN -180 AND 180),
  checked_at TEXT NOT NULL,
  UNIQUE(user_id, place_id)
);
CREATE INDEX IF NOT EXISTS idx_discovery_checkins_recent_place
  ON discovery_checkins(place_id, checked_at DESC);
CREATE INDEX IF NOT EXISTS idx_discovery_checkins_recent_area
  ON discovery_checkins(latitude, longitude, checked_at DESC);
