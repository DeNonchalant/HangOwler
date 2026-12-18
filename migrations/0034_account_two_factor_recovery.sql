-- One-time recovery codes for account two-factor authentication. Only salted SHA-256 hashes are stored;
-- the plaintext codes are shown to the person once, when 2FA is enabled.
CREATE TABLE IF NOT EXISTS account_two_factor_recovery_codes (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  code_hash TEXT NOT NULL,
  created_at TEXT NOT NULL,
  used_at TEXT
);
CREATE INDEX IF NOT EXISTS account_two_factor_recovery_lookup
  ON account_two_factor_recovery_codes(user_id, code_hash);
