import test from "node:test";
import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { DatabaseSync } from "node:sqlite";

// Applies every migration, in the order `wrangler d1 migrations apply` uses, to a throwaway database.
function migratedDatabase(): DatabaseSync {
  const db = new DatabaseSync(":memory:");
  const files = readdirSync(new URL("../migrations/", import.meta.url)).filter((name) => name.endsWith(".sql")).sort();
  for (const file of files) {
    try { db.exec(readFileSync(new URL(`../migrations/${file}`, import.meta.url), "utf8")); }
    catch (cause) { assert.fail(`migration ${file} failed to apply: ${cause instanceof Error ? cause.message : cause}`); }
  }
  return db;
}
const tables = (db: DatabaseSync) => new Set((db.prepare("SELECT name FROM sqlite_master WHERE type='table'").all() as Array<{ name: string }>).map((row) => row.name));
const columns = (db: DatabaseSync, table: string) => new Set((db.prepare(`PRAGMA table_info(${table})`).all() as Array<{ name: string }>).map((row) => row.name));

test("all migrations apply cleanly and create every table the signup and session code needs", () => {
  const db = migratedDatabase();
  for (const table of ["users", "firebase_identities", "auth_sessions", "auth_login_attempts"]) assert.ok(tables(db).has(table), `missing table ${table}`);
  for (const column of ["id", "username", "public_username", "display_name", "password_hash", "password_salt", "bio", "profile_visibility", "status", "created_at"]) {
    assert.ok(columns(db, "users").has(column), `users.${column} missing`);
  }
});

test("regression: migration 0032 provides the auth_sessions table the Worker inserts into", () => {
  const db = migratedDatabase();
  db.prepare("INSERT INTO users (id, username, display_name, password_hash, password_salt, created_at) VALUES ('u1','a@example.com','A','h','s','t')").run();
  // The exact column list used by createSessionToken() in worker/index.ts.
  db.prepare("INSERT INTO auth_sessions (id,user_id,device_name,platform,user_agent,created_at,last_seen_at,expires_at) VALUES (?,?,?,?,?,?,?,?)")
    .run("s1", "u1", "Android device", "Android", "ua", "t", "t", "9999");
  assert.equal((db.prepare("SELECT count(*) AS n FROM auth_sessions WHERE user_id='u1' AND revoked_at IS NULL").get() as { n: number }).n, 1);
});

test("public usernames are unique case-insensitively and an email-based private id never collides with them", () => {
  const db = migratedDatabase();
  const insert = db.prepare("INSERT INTO users (id, username, public_username, display_name, password_hash, password_salt, created_at) VALUES (?,?,?,?,?,?,?)");
  insert.run("u1", "one@example.com", null, "One", "h", "s", "t");
  insert.run("u2", "two@example.com", null, "Two", "h", "s", "t");
  assert.equal(db.prepare("UPDATE users SET public_username = ? WHERE id = ?").run("Owl_One", "u1").changes, 1);
  assert.throws(() => db.prepare("UPDATE users SET public_username = ? WHERE id = ?").run("owl_one", "u2"), /UNIQUE constraint failed/);
  assert.throws(() => insert.run("u3", "one@example.com", null, "Dup", "h", "s", "t"), /UNIQUE constraint failed/);
  // Many accounts may still be waiting for a username at the same time.
  insert.run("u4", "four@example.com", null, "Four", "h", "s", "t");
  assert.equal((db.prepare("SELECT public_username AS p FROM users WHERE id='u4'").get() as { p: string | null }).p, null);
});

test("profile defaults are initialised for a freshly created account", () => {
  const db = migratedDatabase();
  db.prepare("INSERT INTO users (id, username, display_name, password_hash, password_salt, created_at) VALUES ('u1','a@example.com','HangOwler User','h','s','t')").run();
  const row = db.prepare("SELECT profile_visibility, status FROM users WHERE id='u1'").get() as { profile_visibility: string; status: string };
  assert.equal(row.profile_visibility, "public");
  assert.equal(row.status, "Online");
});

test("an existing legacy account survives the public-username migration with its data intact", () => {
  const db = new DatabaseSync(":memory:");
  const files = readdirSync(new URL("../migrations/", import.meta.url)).filter((name) => name.endsWith(".sql")).sort();
  for (const file of files.filter((name) => name < "0003")) db.exec(readFileSync(new URL(`../migrations/${file}`, import.meta.url), "utf8"));
  const insert = db.prepare("INSERT INTO users (id, username, display_name, password_hash, password_salt, created_at) VALUES (?,?,?,?,?,?)");
  insert.run("legacy1", "oldowl", "Old Owl", "hash", "salt", "t");
  insert.run("legacy2", "old@example.com", "Email Owl", "hash", "salt", "t");
  for (const file of files.filter((name) => name >= "0003")) db.exec(readFileSync(new URL(`../migrations/${file}`, import.meta.url), "utf8"));
  const rows = (db.prepare("SELECT id, display_name, password_hash, public_username FROM users ORDER BY id").all() as Array<Record<string, string | null>>).map((row) => ({ ...row }));
  assert.deepEqual(rows, [
    { id: "legacy1", display_name: "Old Owl", password_hash: "hash", public_username: "oldowl" },
    { id: "legacy2", display_name: "Email Owl", password_hash: "hash", public_username: null }
  ]);
});

test("Discovery events have validated, unique Otapp ticket links and an upcoming-event index", () => {
  const db = migratedDatabase();
  assert.ok(tables(db).has("discovery_events"), "discovery_events table missing");
  for (const column of ["id", "title", "venue", "starts_at", "ticket_url", "created_by", "created_at"]) {
    assert.ok(columns(db, "discovery_events").has(column), `discovery_events.${column} missing`);
  }
  db.prepare("INSERT INTO users (id, username, display_name, password_hash, password_salt, created_at) VALUES ('u1','one@example.com','One','h','s','t')").run();
  const insert = db.prepare("INSERT INTO discovery_events (id,title,venue,starts_at,ticket_url,created_by,created_at) VALUES (?,?,?,?,?,?,?)");
  insert.run("e1","Zanzibar Festival","Kendwa Rocks","2027-01-01T18:00:00.000Z","https://otapp.co.tz/events/ticket-selection?eid=one","u1","t");
  assert.throws(() => insert.run("e2","Another Festival","Kendwa Rocks","2027-01-02T18:00:00.000Z","https://otapp.co.tz/events/ticket-selection?eid=one","u1","t"), /UNIQUE constraint failed/);
  assert.equal((db.prepare("SELECT count(*) AS n FROM discovery_events WHERE starts_at >= '2027-01-01T00:00:00.000Z'").get() as { n:number }).n,1);
});
