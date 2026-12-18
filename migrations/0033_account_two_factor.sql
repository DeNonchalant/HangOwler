-- Optional account-level TOTP required at sign-in only when enabled.
CREATE TABLE IF NOT EXISTS account_two_factor (
  user_id TEXT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  secret_ciphertext TEXT NOT NULL,
  enabled INTEGER NOT NULL DEFAULT 0 CHECK (enabled IN (0,1)),
  last_counter INTEGER NOT NULL DEFAULT -1,
  created_at TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS auth_two_factor_challenges (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  created_at TEXT NOT NULL,
  expires_at TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS auth_two_factor_challenges_expiry
  ON auth_two_factor_challenges(expires_at);
