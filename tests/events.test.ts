import test from "node:test";
import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { DatabaseSync } from "node:sqlite";
import {
  classifyCategory, eventWindow, expireFinishedEvents, parseIcs, parseIcsDate, parseJsonFeed, runScheduledEventSync,
  safeHttpsUrl, sameEvent, syncEventSource, validateSubmission, publicEvent, publicVerification, normalizeEventId,
  EVENT_COLUMNS, EVENT_ID_PATTERN, RESERVED_EVENT_SEGMENTS,
  type EventDb, type EventRow, type EventSourceRow, type FetchLike
} from "../worker/events.ts";

const worker = readFileSync(new URL("../worker/index.ts", import.meta.url), "utf8");

// Minimal D1-shaped adapter over node:sqlite so the real SQL and real migrations are exercised.
function d1(db: DatabaseSync): EventDb {
  return { prepare(query: string) { return { bind(...values: unknown[]) {
    const statement = db.prepare(query);
    return {
      async run() { return statement.run(...(values as never[])); },
      async all<T>() { return { results: statement.all(...(values as never[])) as T[] }; },
      async first<T>() { return (statement.get(...(values as never[])) as T | undefined) ?? null; }
    };
  } }; } };
}
function migrated(): DatabaseSync {
  const db = new DatabaseSync(":memory:");
  for (const file of readdirSync(new URL("../migrations/", import.meta.url)).filter(name => name.endsWith(".sql")).sort()) db.exec(readFileSync(new URL(`../migrations/${file}`, import.meta.url), "utf8"));
  return db;
}
const NOW = Date.parse("2026-12-19T10:00:00Z"); // Sat 19 Dec 2026, 13:00 in Dar es Salaam
function addSource(db: DatabaseSync, kind: "ics" | "json", extra: Partial<EventSourceRow> = {}): EventSourceRow {
  const row = { id: "src1", name: "Test venue calendar", kind, url: "https://calendar.example.co.tz/feed", enabled: 1, default_city: "Zanzibar", default_category: "", trusted: 0, last_synced_at: null, consecutive_failures: 0, ...extra };
  db.prepare("INSERT INTO event_sources (id,name,kind,url,enabled,default_city,default_category,trusted,created_at) VALUES (?,?,?,?,?,?,?,?,?)").run(row.id, row.name, row.kind, row.url, row.enabled, row.default_city, row.default_category, row.trusted, "t");
  return row;
}
const feed = (body: string, status = 200): FetchLike => async () => ({ ok: status < 400, status, text: async () => body });
const ics = (...events: string[]) => "BEGIN:VCALENDAR\r\nVERSION:2.0\r\n" + events.join("") + "END:VCALENDAR\r\n";
const vevent = (uid: string, summary: string, start: string, extra = "") => `BEGIN:VEVENT\r\nUID:${uid}\r\nSUMMARY:${summary}\r\nDTSTART:${start}\r\n${extra}END:VEVENT\r\n`;

test("iCalendar parsing handles folded lines, UTC and local times, GEO, cancellation and unsafe links", () => {
  const parsed = parseIcs(ics(
    vevent("a1", "Sunset DJ session", "20261220T150000Z", "DTEND:20261220T190000Z\r\nLOCATION:The 5th\\, Stone Town\r\nGEO:-6.1659;39.2026\r\nDESCRIPTION:Live DJ on the\r\n  rooftop\r\nURL:https://tickets.example.co.tz/e/1\r\nORGANIZER;CN=\"Moe Space\":mailto:x@example.com\r\n"),
    vevent("a2", "Local time show", "20261221T190000", "STATUS:CANCELLED\r\nURL:http://insecure.example.com/x\r\n")
  ), { city: "Zanzibar", category: "" });
  assert.equal(parsed.length, 2);
  assert.equal(parsed[0].startsAt, "2026-12-20T15:00:00.000Z");
  assert.equal(parsed[0].venue, "The 5th");
  assert.equal(parsed[0].address, "Stone Town");
  assert.deepEqual([parsed[0].latitude, parsed[0].longitude], [-6.1659, 39.2026]);
  assert.equal(parsed[0].description, "Live DJ on the rooftop");
  assert.equal(parsed[0].organizerName, "Moe Space");
  assert.equal(parsed[0].ticketUrl, "https://tickets.example.co.tz/e/1");
  assert.equal(parsed[1].startsAt, "2026-12-21T16:00:00.000Z", "floating times are East Africa Time (UTC+3)");
  assert.equal(parsed[1].status, "cancelled");
  assert.equal(parsed[1].ticketUrl, "", "non-HTTPS links are dropped");
  assert.equal(parseIcsDate("garbage"), null);
});

test("JSON feeds accept both snake and camel case and drop incomplete rows", () => {
  const parsed = parseJsonFeed({ events: [
    { id: "j1", title: "Zanzibar Marathon", start: "2026-12-27T04:00:00Z", venue: "Forodhani", lat: "-6.16", lon: 39.19, price: "TZS 20,000", url: "https://run.example.co.tz" },
    { title: "No date" }, null, { name: "Postponed gala", startsAt: "2026-12-28T16:00:00Z", status: "Postponed" }
  ] }, { city: "Zanzibar", category: "" });
  assert.equal(parsed.length, 2);
  assert.equal(parsed[0].category, "sports");
  assert.equal(parsed[0].latitude, -6.16);
  assert.equal(parsed[0].city, "Zanzibar");
  assert.equal(parsed[1].status, "postponed");
});

test("category classification and duplicate matching", () => {
  assert.equal(classifyCategory("Sunset beach party", ""), "beach_party");
  assert.equal(classifyCategory("Dar Tech Summit", ""), "business");
  assert.equal(classifyCategory("Sauti za Busara festival", ""), "festival");
  assert.equal(classifyCategory("Unknown thing", "", "cultural"), "cultural", "a valid category hint wins");
  assert.equal(classifyCategory("Quiet evening", ""), "other");
  assert.ok(sameEvent({ title: "The Sunset Session with DJ Marek", startsAt: "2026-12-19T14:30:00Z" }, { title: "Sunset session with DJ Marek!", startsAt: "2026-12-19T15:00:00Z" }));
  assert.ok(!sameEvent({ title: "Sunset session", startsAt: "2026-12-19T14:30:00Z" }, { title: "Sunset session", startsAt: "2026-12-25T14:30:00Z" }));
});

test("today and weekend windows follow East Africa Time", () => {
  assert.equal(eventWindow("today", NOW).to, "2026-12-19T21:00:00.000Z"); // midnight EAT
  const weekendFromSaturday = eventWindow("weekend", NOW);
  assert.equal(weekendFromSaturday.from, "2026-12-18T21:00:00.000Z");
  assert.equal(weekendFromSaturday.to, "2026-12-20T21:00:00.000Z");
  const wednesday = Date.parse("2026-12-23T08:00:00Z");
  assert.equal(eventWindow("weekend", wednesday).from, "2026-12-25T21:00:00.000Z", "next Saturday starts Friday 21:00Z");
  assert.equal(eventWindow("upcoming", NOW).to, null);
});

test("safeHttpsUrl rejects non-HTTPS, credentials, localhost and IP literals", () => {
  assert.equal(safeHttpsUrl("https://events.example.co.tz/a"), "https://events.example.co.tz/a");
  for (const bad of ["http://example.com", "https://user:pw@example.com", "https://localhost/x", "https://127.0.0.1/x", "https://[::1]/x", "javascript:alert(1)", "not a url", 5]) assert.equal(safeHttpsUrl(bad), "");
});

test("sync creates, updates, de-duplicates and hides events that disappear from the feed", async () => {
  const db = migrated(), store = d1(db), source = addSource(db, "ics");
  const first = await syncEventSource(store, source, feed(ics(vevent("e1", "Beach brunch", "20261220T100000Z"), vevent("e2", "Art show", "20261221T100000Z"))), NOW);
  assert.equal(first.ok, true);
  assert.equal(first.outcome?.created, 2);
  assert.equal((db.prepare("SELECT verification FROM events WHERE external_id='e1'").get() as { verification: string }).verification, "unverified", "untrusted feeds are never auto-verified");

  const unchanged = await syncEventSource(store, source, feed(ics(vevent("e1", "Beach brunch", "20261220T100000Z"), vevent("e2", "Art show", "20261221T100000Z"))), NOW + 1000);
  assert.equal(unchanged.outcome?.unchanged, 2);

  // Organiser reschedules e1, cancels e2 and e2's sibling vanishes; moderator verification must survive an edit.
  db.prepare("UPDATE events SET verification='verified' WHERE external_id='e1'").run();
  const changed = await syncEventSource(store, source, feed(ics(vevent("e1", "Beach brunch", "20261220T120000Z", "LOCATION:Nungwi Beach\r\n"), vevent("e2", "Art show", "20261221T100000Z", "STATUS:CANCELLED\r\n"))), NOW + 2000);
  assert.equal(changed.outcome?.updated, 2);
  const e1 = db.prepare("SELECT starts_at, venue, verification FROM events WHERE external_id='e1'").get() as { starts_at: string; venue: string; verification: string };
  assert.deepEqual({ ...e1 }, { starts_at: "2026-12-20T12:00:00.000Z", venue: "Nungwi Beach", verification: "verified" });
  assert.equal((db.prepare("SELECT status FROM events WHERE external_id='e2'").get() as { status: string }).status, "cancelled");

  const dropped = await syncEventSource(store, source, feed(ics(vevent("e1", "Beach brunch", "20261220T120000Z", "LOCATION:Nungwi Beach\r\n"))), NOW + 3000);
  assert.equal(dropped.ok, true);
  assert.equal((db.prepare("SELECT status FROM events WHERE external_id='e1'").get() as { status: string }).status, "scheduled");
  const e2 = db.prepare("SELECT status FROM events WHERE external_id='e2'").get() as { status: string };
  assert.ok(e2.status === "cancelled" || e2.status === "removed");
});

test("a second source describing the same event does not create a duplicate row", async () => {
  const db = migrated(), store = d1(db);
  const one = addSource(db, "ics"), two = addSource(db, "json", { id: "src2", url: "https://other.example.co.tz/feed.json" });
  await syncEventSource(store, one, feed(ics(vevent("x", "Sauti za Busara", "20261222T150000Z"))), NOW);
  const result = await syncEventSource(store, two, feed(JSON.stringify([{ id: "y", title: "Sauti za Busara", start: "2026-12-22T15:00:00Z", image: "https://img.example.co.tz/c.jpg", description: "Full programme" }])), NOW);
  assert.equal(result.outcome?.duplicates, 1);
  assert.equal((db.prepare("SELECT COUNT(*) AS n FROM events WHERE title='Sauti za Busara'").get() as { n: number }).n, 1);
  const row = db.prepare("SELECT description, cover_image_url FROM events WHERE title='Sauti za Busara'").get() as { description: string; cover_image_url: string };
  assert.deepEqual({ ...row }, { description: "Full programme", cover_image_url: "https://img.example.co.tz/c.jpg" }, "the richer feed fills blanks");
});

test("a failing, oversize or empty feed never wipes existing listings and the failure is recorded", async () => {
  const db = migrated(), store = d1(db), source = addSource(db, "ics");
  await syncEventSource(store, source, feed(ics(vevent("e1", "Keep me", "20261223T100000Z"))), NOW);
  const http = await syncEventSource(store, source, feed("", 503), NOW + 1000);
  assert.equal(http.ok, false);
  const empty = await syncEventSource(store, source, feed(ics()), NOW + 2000);
  assert.equal(empty.message, "empty");
  const big = await syncEventSource(store, source, feed("x".repeat(1_600_000)), NOW + 3000);
  assert.equal(big.ok, false);
  assert.equal((db.prepare("SELECT status FROM events WHERE external_id='e1'").get() as { status: string }).status, "scheduled");
  const state = db.prepare("SELECT last_status, consecutive_failures FROM event_sources WHERE id='src1'").get() as { last_status: string; consecutive_failures: number };
  assert.equal(state.last_status, "error");
  assert.ok(state.consecutive_failures >= 1);
  const insecure = await syncEventSource(store, { ...source, url: "http://insecure.example.com/feed" }, feed(ics()), NOW);
  assert.equal(insecure.ok, false);
});

test("expiry completes finished events and the scheduled sync only touches due sources", async () => {
  const db = migrated(), store = d1(db), source = addSource(db, "ics");
  await syncEventSource(store, source, feed(ics(vevent("past", "Earlier show", "20261201T100000Z"), vevent("soon", "Tonight", "20261219T160000Z"))), NOW);
  await expireFinishedEvents(store, NOW);
  assert.equal((db.prepare("SELECT status FROM events WHERE external_id='past'").get() as { status: string }).status, "completed");
  assert.equal((db.prepare("SELECT status FROM events WHERE external_id='soon'").get() as { status: string }).status, "scheduled");
  let calls = 0;
  const counting: FetchLike = async () => { calls++; return { ok: true, status: 200, text: async () => ics(vevent("soon", "Tonight", "20261219T160000Z")) }; };
  await runScheduledEventSync(store, counting, NOW + 5 * 60 * 1000);
  assert.equal(calls, 0, "synced 5 minutes ago, not due yet");
  const ran = await runScheduledEventSync(store, counting, NOW + 31 * 60 * 1000);
  assert.equal(calls, 1);
  assert.equal(ran.synced, 1);
});

test("organiser submissions are validated", () => {
  const ok = validateSubmission({ title: "Stone Town Poetry Night", venue: "Old Fort", startsAt: "2026-12-26T16:00:00Z", ticketUrl: "https://tickets.example.co.tz/p", city: "Zanzibar" }, NOW);
  assert.equal(ok.ok, true);
  if (ok.ok) assert.equal(ok.event.category, "cultural");
  for (const [input, fragment] of [
    [{ title: "ab", venue: "x1", startsAt: "2026-12-26T16:00:00Z" }, "event name"],
    [{ title: "Past event", venue: "Venue", startsAt: "2026-12-01T16:00:00Z" }, "future"],
    [{ title: "Bad link", venue: "Venue", startsAt: "2026-12-26T16:00:00Z", ticketUrl: "http://x.com" }, "HTTPS"],
    [{ title: "Half pin", venue: "Venue", startsAt: "2026-12-26T16:00:00Z", latitude: -6 }, "latitude and longitude"],
    [{ title: "Ends early", venue: "Venue", startsAt: "2026-12-26T16:00:00Z", endsAt: "2026-12-26T15:00:00Z" }, "end time"]
  ] as const) {
    const result = validateSubmission(input as Record<string, unknown>, NOW);
    assert.equal(result.ok, false);
    if (!result.ok) assert.match(result.error, new RegExp(fragment));
  }
});

test("migration backfills existing listings as unverified, and the public shape never over-claims", () => {
  const db = migrated();
  const total = (db.prepare("SELECT COUNT(*) AS n FROM events").get() as { n: number }).n;
  const listed = (db.prepare("SELECT COUNT(*) AS n FROM public_discovery_events").get() as { n: number }).n;
  assert.equal(total, listed);
  assert.equal((db.prepare("SELECT COUNT(*) AS n FROM events WHERE verification='verified'").get() as { n: number }).n, 0);
  const row = db.prepare(`SELECT ${EVENT_COLUMNS} FROM events LIMIT 1`).get() as unknown as EventRow;
  const shaped = publicEvent(row);
  assert.notEqual(shaped.verification, "verified", "nothing is reported verified without a moderator action");
  assert.equal(shaped.coverImageUrl, null, "no cover image is invented");
  assert.equal(shaped.location, null, "no map pin is invented");
});

test("attributed public listings are reported as source_listed, never verified, while the database stays unverified", () => {
  const db = migrated();
  const listing = db.prepare(`SELECT ${EVENT_COLUMNS} FROM events WHERE source_type='listing' LIMIT 1`).get() as unknown as EventRow;
  assert.ok(listing, "the migration backfills attributed public listings");
  assert.equal(listing.verification, "unverified", "the stored state is only changed by a moderator");
  assert.equal(publicEvent(listing).verification, "source_listed");
  assert.equal(publicVerification({ verification: "unverified", source_type: "feed" }), "source_listed");
  // Anonymous submissions are not attributed to any source, so they stay plainly unverified.
  assert.equal(publicVerification({ verification: "unverified", source_type: "community" }), "unverified");
  assert.equal(publicVerification({ verification: "unverified", source_type: "organizer" }), "unverified");
  // A moderator decision always wins over the source label.
  assert.equal(publicVerification({ verification: "verified", source_type: "listing" }), "verified");
  assert.equal(publicVerification({ verification: "rejected", source_type: "listing" }), "rejected");
});

test("backfilled events keep readable ids, and every event route accepts them (opening one must not 404)", () => {
  const db = migrated();
  const listing = db.prepare("SELECT id FROM events WHERE source_type='listing' LIMIT 1").get() as { id: string };
  assert.ok(!/^[a-f0-9-]{36}$/i.test(listing.id), "backfilled listings do not have UUID ids: " + listing.id);
  const route = (suffix: string) => new RegExp("^/api/events/(" + EVENT_ID_PATTERN + ")" + suffix + "$", "i");
  const uuid = "3f2b8c1e-9d44-4a77-8f10-2c5e7a9b1d00";
  for (const id of [listing.id, "event_mama_day_out", uuid]) {
    assert.ok(route("").test("/api/events/" + id), "detail route accepts " + id);
    assert.ok(route("/tickets").test("/api/events/" + id + "/tickets"), "tickets route accepts " + id);
    assert.ok(route("/(verify|status)").test("/api/events/" + id + "/verify"), "moderation route accepts " + id);
  }
  for (const bad of ["a/b", "x".repeat(81), "event id", "event%20id", ".."]) {
    assert.ok(!route("").test("/api/events/" + bad), "detail route rejects " + bad);
  }
  assert.equal(normalizeEventId(uuid.toUpperCase()), uuid, "UUIDs are stored lower-case");
  assert.equal(normalizeEventId("event_wabunifu_3"), "event_wabunifu_3", "readable ids are never altered");
  assert.ok(RESERVED_EVENT_SEGMENTS.has("sources") && RESERVED_EVENT_SEGMENTS.has("sync"));
  // The real lookup the detail route performs finds a backfilled event by its readable id.
  const found = db.prepare("SELECT " + EVENT_COLUMNS + " FROM events WHERE id = ? AND status != 'removed' AND verification != 'rejected'").get(normalizeEventId(listing.id)) as unknown as EventRow | undefined;
  assert.ok(found, "the detail query returns the backfilled event");
  assert.equal(publicEvent(found!).id, listing.id);
  // And a moderator can verify it, after which it is reported as verified.
  db.prepare("UPDATE events SET verification='verified', verified_at='2026-12-20T00:00:00Z' WHERE id = ?").run(normalizeEventId(listing.id));
  const verified = db.prepare("SELECT " + EVENT_COLUMNS + " FROM events WHERE id = ?").get(listing.id) as unknown as EventRow;
  assert.equal(publicEvent(verified).verification, "verified");
});

test("Worker event routes resolve ids through the shared pattern and keep the reserved routes reachable", () => {
  assert.match(worker, /EVENT_ID_PATTERN/);
  assert.match(worker, /eventIdRoute\("\/tickets"\)/);
  assert.match(worker, /eventIdRoute\(""\)/);
  assert.match(worker, /eventIdRoute\("\/\(verify\|status\)"\)/);
  assert.match(worker, /RESERVED_EVENT_SEGMENTS\.has\(eventMatch\[1\]\)/);
  assert.doesNotMatch(worker, /\/\^\\\/api\\\/events\\\/\(\[a-f0-9-\]\{36\}\)/, "no event route is limited to UUID ids any more");
  assert.doesNotMatch(worker, /moderation\[1\]\.toLowerCase\(\)/, "legacy ids are not lower-cased");
});

test("Worker exposes the events API, moderation guard and cron sync", () => {
  assert.match(worker, /path === "\/api\/events"/);
  assert.match(worker, /This event is no longer listed/);
  assert.match(worker, /EVENTS_ADMIN_TOKEN/);
  assert.match(worker, /runScheduledEventSync\(env\.DB/);
  assert.match(worker, /unverified until a moderator confirms/);
});

test("Android Events screen uses the platform API, falls back safely and exposes detail, share and map actions", () => {
  const dir = "../native-android/app/src/main/java/com/hangowler/nativebeta/";
  const main = readFileSync(new URL(dir + "MainActivity.kt", import.meta.url), "utf8");
  const apiSource = readFileSync(new URL(dir + "HangOwlerApi.kt", import.meta.url), "utf8");
  assert.match(apiSource, /suspend fun events\(whenFilter: String\)/);
  assert.match(apiSource, /suspend fun eventDetail\(eventId: String\)/);
  assert.match(apiSource, /suspend fun submitEvent\(/);
  assert.match(main, /api\.events\(selectedWhen\)/);
  assert.match(main, /platform\.status == 404 \|\| platform\.status == 405/);
  assert.match(main, /api\.eventDetail\(current\.optString\("id"\)\)/);
  assert.match(main, /This event is no longer listed\./);
  // Opening an event must never close it just because the detail lookup 404s: the list decides whether it is gone.
  const detailEffect = main.slice(main.indexOf("val currentId = current.optString(\"id\")"), main.indexOf("val events = remember(result?.raw, usingPlatform)"));
  assert.ok(detailEffect.length > 0, "detail refresh effect found");
  assert.match(detailEffect, /else if \(fresh\.status == 404\) \{\s*\/\/[^\n]*\n[^]*loadEvents\(\)/);
  assert.match(detailEffect, /val stillListed = refreshed == null \|\|/);
  assert.match(detailEffect, /if \(!stillListed && selectedEvent\?\.optString\("id"\) == currentId\)/);
  assert.doesNotMatch(detailEffect, /\} else if \(fresh\.status == 404\) \{\s*selectedEvent = null/, "a bare 404 no longer dismisses the sheet");
  assert.match(main, /fun shareEvent\(event: JSONObject\)/);
  assert.match(main, /fun openEventOnMap\(event: JSONObject\)/);
  assert.match(main, /"weekend" to "This weekend"/);
  assert.match(main, /private fun EventCoverImage/);
});
