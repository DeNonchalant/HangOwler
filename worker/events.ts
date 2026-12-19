// HangOwler Events platform: parsing, normalisation, de-duplication, time windows and the sync engine.
// Everything here is independent of any ticketing vendor. Events only enter the database from
// registered public feeds (iCalendar or JSON), organiser/member submissions, or attributed listings.

export const EVENT_CATEGORIES = ["music","festival","concert","sports","beach_party","social","business","cultural","movies","arts","food","other"] as const;
export type EventCategory = typeof EVENT_CATEGORIES[number];
export const EVENT_STATUSES = ["scheduled","postponed","cancelled","completed","removed"] as const;

const TZ_OFFSET_MS = 3 * 60 * 60 * 1000; // East Africa Time has no daylight saving.
const DAY_MS = 24 * 60 * 60 * 1000;
const DEFAULT_EVENT_LENGTH_MS = 6 * 60 * 60 * 1000;

export interface EventDb {
  prepare(query: string): {
    bind(...values: unknown[]): {
      run(): Promise<unknown>;
      all<T = unknown>(): Promise<{ results: T[] }>;
      first<T = unknown>(): Promise<T | null>;
    };
  };
}

export interface NormalizedEvent {
  externalId: string;
  title: string;
  description: string;
  coverImageUrl: string;
  startsAt: string;
  endsAt: string | null;
  venue: string;
  address: string;
  city: string;
  latitude: number | null;
  longitude: number | null;
  organizerName: string;
  organizerUrl: string;
  category: EventCategory;
  ticketUrl: string;
  priceLabel: string;
  status: "scheduled" | "postponed" | "cancelled";
}

export interface EventSourceRow {
  id: string; name: string; kind: "ics" | "json"; url: string; enabled: number;
  default_city: string; default_category: string; trusted: number;
  last_synced_at: string | null; consecutive_failures: number;
}

// ---------- small helpers ----------
export function safeHttpsUrl(value: unknown, maxLength = 600): string {
  if (typeof value !== "string") return "";
  const trimmed = value.trim();
  if (!trimmed || trimmed.length > maxLength) return "";
  try {
    const parsed = new URL(trimmed);
    if (parsed.protocol !== "https:" || parsed.username || parsed.password) return "";
    if (!isPublicHostname(parsed.hostname)) return "";
    return parsed.toString();
  } catch { return ""; }
}

export function isPublicHostname(hostname: string): boolean {
  const host = hostname.toLowerCase();
  if (!host.includes(".") || host === "localhost" || host.endsWith(".local") || host.endsWith(".internal")) return false;
  if (/^\d+\.\d+\.\d+\.\d+$/.test(host)) return false; // no raw IPv4 literals
  if (host.startsWith("[") || host.includes(":")) return false; // no IPv6 literals
  return true;
}

function clean(value: unknown, max: number): string {
  return typeof value === "string" ? value.replace(/[\u0000-\u0008\u000b\u000c\u000e-\u001f]/g, "").replace(/\s+/g, " ").trim().slice(0, max) : "";
}
function cleanMultiline(value: unknown, max: number): string {
  return typeof value === "string" ? value.replace(/[\u0000-\u0008\u000b\u000c\u000e-\u001f]/g, "").replace(/\r\n?/g, "\n").replace(/\n{3,}/g, "\n\n").trim().slice(0, max) : "";
}
function finiteCoordinate(value: unknown, limit: number): number | null {
  const number = typeof value === "string" && value.trim() ? Number(value) : value;
  return typeof number === "number" && Number.isFinite(number) && Math.abs(number) <= limit ? number : null;
}

export async function sha256Hex(text: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return Array.from(new Uint8Array(digest)).map(byte => byte.toString(16).padStart(2, "0")).join("");
}

export function normalizeTitle(title: string): string {
  return title.toLowerCase().normalize("NFKD").replace(/[\u0300-\u036f]/g, "").replace(/[^a-z0-9]+/g, " ").replace(/\b(the|a|an|at|with|presents|live)\b/g, " ").replace(/\s+/g, " ").trim();
}
export function eventFingerprint(title: string, startsAt: string, venue: string): string {
  return [startsAt.slice(0, 10), normalizeTitle(title), normalizeTitle(venue)].join("|");
}
export function sameEvent(a: { title: string; startsAt: string }, b: { title: string; startsAt: string }): boolean {
  const gap = Math.abs(Date.parse(a.startsAt) - Date.parse(b.startsAt));
  if (!Number.isFinite(gap) || gap > DAY_MS) return false;
  const left = normalizeTitle(a.title), right = normalizeTitle(b.title);
  if (!left || !right) return false;
  return left === right || (Math.min(left.length, right.length) >= 8 && (left.includes(right) || right.includes(left)));
}

export function classifyCategory(title: string, description = "", hint = ""): EventCategory {
  const wanted = hint.toLowerCase().trim().replace(/[\s-]+/g, "_");
  if ((EVENT_CATEGORIES as readonly string[]).includes(wanted)) return wanted as EventCategory;
  const text = (title + " " + description + " " + hint).toLowerCase();
  const has = (...words: string[]) => words.some(word => new RegExp("\\b" + word + "\\b").test(text));
  if (has("beach party", "beach club", "beach brunch", "sunset party")) return "beach_party";
  if (has("festival", "carnival", "fest")) return "festival";
  if (has("concert", "live in concert", "tour")) return "concert";
  if (has("football", "match", "marathon", "tournament", "league", "race", "run", "sports", "basketball", "rugby", "cricket")) return "sports";
  if (has("film", "movie", "cinema", "screening", "premiere")) return "movies";
  if (has("conference", "summit", "expo", "networking", "business", "startup", "workshop", "forum", "trade fair")) return "business";
  if (has("exhibition", "gallery", "museum", "heritage", "cultural", "culture", "theatre", "theater", "poetry", "taarab")) return "cultural";
  if (has("art", "paint", "craft", "design")) return "arts";
  if (has("dj", "music", "nightlife", "club", "party", "live band", "afrobeats", "bongo flava", "jazz")) return "music";
  if (has("brunch", "food", "dinner", "tasting", "wine")) return "food";
  if (has("meetup", "social", "community", "reunion", "gathering", "mixer", "family")) return "social";
  return "other";
}

// ---------- time windows (East Africa Time) ----------
export type EventWhen = "today" | "weekend" | "upcoming" | "all";
export function eventWindow(when: EventWhen, nowMs: number): { from: string; to: string | null } {
  const local = nowMs + TZ_OFFSET_MS;
  const startOfToday = Math.floor(local / DAY_MS) * DAY_MS - TZ_OFFSET_MS;
  const iso = (ms: number) => new Date(ms).toISOString();
  if (when === "today") return { from: iso(nowMs - DEFAULT_EVENT_LENGTH_MS), to: iso(startOfToday + DAY_MS) };
  if (when === "weekend") {
    const weekday = new Date(local).getUTCDay(); // 0 Sunday … 6 Saturday
    if (weekday === 6) return { from: iso(startOfToday), to: iso(startOfToday + 2 * DAY_MS) };
    if (weekday === 0) return { from: iso(startOfToday), to: iso(startOfToday + DAY_MS) };
    const saturday = startOfToday + (6 - weekday) * DAY_MS;
    return { from: iso(saturday), to: iso(saturday + 2 * DAY_MS) };
  }
  return { from: iso(nowMs - DEFAULT_EVENT_LENGTH_MS), to: null };
}

// ---------- iCalendar parsing ----------
function unfoldIcs(text: string): string[] {
  const raw = text.replace(/\r\n?/g, "\n").split("\n");
  const lines: string[] = [];
  for (const line of raw) {
    if ((line.startsWith(" ") || line.startsWith("\t")) && lines.length) lines[lines.length - 1] += line.slice(1);
    else lines.push(line);
  }
  return lines;
}
function icsUnescape(value: string): string {
  return value.replace(/\\n/gi, "\n").replace(/\\,/g, ",").replace(/\\;/g, ";").replace(/\\\\/g, "\\");
}
export function parseIcsDate(value: string, params = ""): string | null {
  const match = value.trim().match(/^(\d{4})(\d{2})(\d{2})(?:T(\d{2})(\d{2})(\d{2})?(Z)?)?$/);
  if (!match) return null;
  const [, year, month, day, hour = "00", minute = "00", second = "00", zulu] = match;
  const base = Date.UTC(+year, +month - 1, +day, +hour, +minute, +second);
  if (!Number.isFinite(base)) return null;
  let ms = base;
  if (!zulu) {
    // Floating or TZID times: only Africa/Nairobi, Africa/Dar_es_Salaam, Africa/Zanzibar (UTC+3) are understood;
    // anything else is treated as East Africa Time, which is what a Tanzanian feed means by a local time.
    ms = base - TZ_OFFSET_MS;
  }
  if (/VALUE=DATE(?!-)/.test(params) && !value.includes("T")) ms = base - TZ_OFFSET_MS;
  return new Date(ms).toISOString();
}

export function parseIcs(text: string, fallback: { city: string; category: string }): NormalizedEvent[] {
  const events: NormalizedEvent[] = [];
  let current: Array<{ name: string; params: string; value: string }> | null = null;
  for (const line of unfoldIcs(text)) {
    if (line === "BEGIN:VEVENT") { current = []; continue; }
    if (line === "END:VEVENT") {
      if (current) {
        const get = (name: string) => current!.find(entry => entry.name === name);
        const startEntry = get("DTSTART"), endEntry = get("DTEND");
        const startsAt = startEntry ? parseIcsDate(startEntry.value, startEntry.params) : null;
        const title = clean(icsUnescape(get("SUMMARY")?.value ?? ""), 140);
        if (startsAt && title) {
          const endsAt = endEntry ? parseIcsDate(endEntry.value, endEntry.params) : null;
          const statusRaw = (get("STATUS")?.value ?? "").toUpperCase();
          const geo = (get("GEO")?.value ?? "").split(";");
          const description = cleanMultiline(icsUnescape(get("DESCRIPTION")?.value ?? ""), 4000);
          const organizerEntry = get("ORGANIZER");
          const cn = organizerEntry?.params.match(/CN=("([^"]*)"|[^;]*)/);
          const attach = current.find(entry => entry.name === "ATTACH" && /^https:/i.test(entry.value) && (/FMTTYPE=image\//i.test(entry.params) || /\.(png|jpe?g|webp)(\?|$)/i.test(entry.value)));
          const location = clean(icsUnescape(get("LOCATION")?.value ?? ""), 240);
          const [venue, ...addressParts] = location.split(",");
          events.push({
            externalId: clean(get("UID")?.value ?? "", 200) || title + "|" + startsAt,
            title, description,
            coverImageUrl: safeHttpsUrl(attach?.value),
            startsAt, endsAt: endsAt && endsAt > startsAt ? endsAt : null,
            venue: clean(venue, 160), address: clean(addressParts.join(","), 200), city: fallback.city,
            latitude: finiteCoordinate(geo[0], 90), longitude: finiteCoordinate(geo[1], 180),
            organizerName: clean(cn ? (cn[2] ?? cn[1]) : "", 120), organizerUrl: "",
            category: classifyCategory(title, description, fallback.category),
            ticketUrl: safeHttpsUrl(get("URL")?.value), priceLabel: "",
            status: statusRaw === "CANCELLED" ? "cancelled" : "scheduled"
          });
        }
      }
      current = null; continue;
    }
    if (!current) continue;
    const colon = line.indexOf(":");
    if (colon < 1) continue;
    const head = line.slice(0, colon), value = line.slice(colon + 1);
    const semicolon = head.indexOf(";");
    current.push({ name: (semicolon < 0 ? head : head.slice(0, semicolon)).toUpperCase(), params: semicolon < 0 ? "" : head.slice(semicolon + 1), value });
  }
  return events;
}

// ---------- JSON feed parsing ----------
// Accepts {events:[…]} or a bare array. Field names are intentionally forgiving (snake or camel case).
export function parseJsonFeed(payload: unknown, fallback: { city: string; category: string }): NormalizedEvent[] {
  const list = Array.isArray(payload) ? payload : (payload && typeof payload === "object" && Array.isArray((payload as Record<string, unknown>).events) ? (payload as Record<string, unknown>).events as unknown[] : []);
  const out: NormalizedEvent[] = [];
  for (const raw of list.slice(0, 500)) {
    if (!raw || typeof raw !== "object") continue;
    const item = raw as Record<string, unknown>;
    const pick = (...keys: string[]) => keys.map(key => item[key]).find(value => value !== undefined && value !== null);
    const title = clean(pick("title", "name"), 140);
    const startRaw = pick("starts_at", "startsAt", "start", "startDate", "start_date");
    const startMs = typeof startRaw === "string" || typeof startRaw === "number" ? Date.parse(String(startRaw)) : NaN;
    if (!title || !Number.isFinite(startMs)) continue;
    const endRaw = pick("ends_at", "endsAt", "end", "endDate", "end_date");
    const endMs = typeof endRaw === "string" ? Date.parse(endRaw) : NaN;
    const description = cleanMultiline(pick("description", "summary"), 4000);
    const statusRaw = clean(pick("status", "eventStatus"), 40).toLowerCase();
    const location = pick("location") as unknown;
    const locObject = location && typeof location === "object" ? location as Record<string, unknown> : {};
    const venue = clean(pick("venue") ?? locObject.name ?? (typeof location === "string" ? location : ""), 160);
    const startsAt = new Date(startMs).toISOString();
    out.push({
      externalId: clean(pick("id", "uid", "external_id", "externalId"), 200) || title + "|" + startsAt,
      title, description,
      coverImageUrl: safeHttpsUrl(pick("cover_image_url", "coverImageUrl", "image", "image_url")),
      startsAt, endsAt: Number.isFinite(endMs) && endMs > startMs ? new Date(endMs).toISOString() : null,
      venue, address: clean(pick("address") ?? locObject.address, 200), city: clean(pick("city"), 80) || fallback.city,
      latitude: finiteCoordinate(pick("latitude", "lat") ?? locObject.latitude, 90),
      longitude: finiteCoordinate(pick("longitude", "lon", "lng") ?? locObject.longitude, 180),
      organizerName: clean(pick("organizer", "organizer_name", "organizerName"), 120),
      organizerUrl: safeHttpsUrl(pick("organizer_url", "organizerUrl")),
      category: classifyCategory(title, description, clean(pick("category"), 40) || fallback.category),
      ticketUrl: safeHttpsUrl(pick("ticket_url", "ticketUrl", "url")),
      priceLabel: clean(pick("price", "price_label", "priceLabel"), 80),
      status: statusRaw.includes("cancel") ? "cancelled" : statusRaw.includes("postpon") ? "postponed" : "scheduled"
    });
  }
  return out;
}

// ---------- persistence ----------
async function contentHash(event: NormalizedEvent): Promise<string> {
  return sha256Hex(JSON.stringify([event.title, event.description, event.coverImageUrl, event.startsAt, event.endsAt, event.venue, event.address, event.city, event.latitude, event.longitude, event.organizerName, event.category, event.ticketUrl, event.priceLabel, event.status]));
}

export interface UpsertOutcome { created: number; updated: number; unchanged: number; duplicates: number; }

export async function upsertFeedEvents(db: EventDb, source: Pick<EventSourceRow, "id" | "name" | "url" | "trusted">, events: NormalizedEvent[], nowIso: string): Promise<UpsertOutcome> {
  const outcome: UpsertOutcome = { created: 0, updated: 0, unchanged: 0, duplicates: 0 };
  for (const event of events) {
    const hash = await contentHash(event);
    const existing = await db.prepare("SELECT id, content_hash, verification FROM events WHERE source_id = ? AND external_id = ?").bind(source.id, event.externalId).first<{ id: string; content_hash: string; verification: string }>();
    if (existing) {
      if (existing.content_hash === hash) {
        await db.prepare("UPDATE events SET last_seen_at = ?, status = CASE WHEN status = 'removed' THEN ? ELSE status END WHERE id = ?").bind(nowIso, event.status, existing.id).run();
        outcome.unchanged++;
      } else {
        // The organiser changed the listing: take the new facts, keep the verification state the moderator set.
        await db.prepare("UPDATE events SET title=?,description=?,cover_image_url=?,starts_at=?,ends_at=?,venue=?,address=?,city=?,latitude=?,longitude=?,organizer_name=?,organizer_url=?,category=?,ticket_url=?,price_label=?,status=?,fingerprint=?,content_hash=?,last_seen_at=?,updated_at=? WHERE id=?")
          .bind(event.title, event.description, event.coverImageUrl, event.startsAt, event.endsAt, event.venue, event.address, event.city, event.latitude, event.longitude, event.organizerName, event.organizerUrl, event.category, event.ticketUrl, event.priceLabel, event.status, eventFingerprint(event.title, event.startsAt, event.venue), hash, nowIso, nowIso, existing.id).run();
        outcome.updated++;
      }
      continue;
    }
    // Same real-world event already listed by another source or a member? Keep one row.
    const dayStart = new Date(Date.parse(event.startsAt) - DAY_MS).toISOString(), dayEnd = new Date(Date.parse(event.startsAt) + DAY_MS).toISOString();
    const nearby = await db.prepare("SELECT id, title, starts_at FROM events WHERE starts_at BETWEEN ? AND ? AND status != 'removed'").bind(dayStart, dayEnd).all<{ id: string; title: string; starts_at: string }>();
    const duplicate = nearby.results.find(row => sameEvent({ title: row.title, startsAt: row.starts_at }, event));
    if (duplicate) {
      // Fill only blanks on the existing row so a richer feed improves it without overwriting moderated data.
      await db.prepare("UPDATE events SET description = CASE WHEN description = '' THEN ? ELSE description END, cover_image_url = CASE WHEN cover_image_url = '' THEN ? ELSE cover_image_url END, ticket_url = CASE WHEN ticket_url = '' THEN ? ELSE ticket_url END, latitude = COALESCE(latitude, ?), longitude = COALESCE(longitude, ?), last_seen_at = ? WHERE id = ?")
        .bind(event.description, event.coverImageUrl, event.ticketUrl, event.latitude, event.longitude, nowIso, duplicate.id).run();
      outcome.duplicates++;
      continue;
    }
    await db.prepare("INSERT INTO events (id,title,description,cover_image_url,starts_at,ends_at,venue,address,city,latitude,longitude,organizer_name,organizer_url,category,ticket_url,price_label,source_type,source_id,source_name,source_url,external_id,status,verification,fingerprint,content_hash,last_seen_at,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,'feed',?,?,?,?,?,?,?,?,?,?,?)")
      .bind(crypto.randomUUID(), event.title, event.description, event.coverImageUrl, event.startsAt, event.endsAt, event.venue, event.address, event.city, event.latitude, event.longitude, event.organizerName, event.organizerUrl, event.category, event.ticketUrl, event.priceLabel, source.id, source.name, source.url, event.externalId, event.status, source.trusted ? "verified" : "unverified", eventFingerprint(event.title, event.startsAt, event.venue), hash, nowIso, nowIso, nowIso).run();
    outcome.created++;
  }
  return outcome;
}

/** Events a feed used to publish but no longer lists are hidden (not deleted) so organisers can restore them. */
export async function markMissingFeedEvents(db: EventDb, sourceId: string, syncStartedAt: string): Promise<void> {
  await db.prepare("UPDATE events SET status='removed', updated_at=? WHERE source_id=? AND status IN ('scheduled','postponed') AND starts_at > ? AND (last_seen_at IS NULL OR last_seen_at < ?)").bind(syncStartedAt, sourceId, syncStartedAt, syncStartedAt).run();
}

/** Moves finished events out of the active listings. Runs on every cron tick; it is a single cheap UPDATE. */
export async function expireFinishedEvents(db: EventDb, nowMs: number): Promise<void> {
  const cutoff = new Date(nowMs - DEFAULT_EVENT_LENGTH_MS).toISOString();
  const nowIso = new Date(nowMs).toISOString();
  await db.prepare("UPDATE events SET status='completed', updated_at=? WHERE status IN ('scheduled','postponed') AND ((ends_at IS NOT NULL AND ends_at < ?) OR (ends_at IS NULL AND starts_at < ?))").bind(nowIso, nowIso, cutoff).run();
}

const MAX_FEED_BYTES = 1_500_000;
export type FetchLike = (url: string, init?: { signal?: AbortSignal; headers?: Record<string, string> }) => Promise<{ ok: boolean; status: number; text(): Promise<string> }>;

export async function syncEventSource(db: EventDb, source: EventSourceRow, fetchImpl: FetchLike, nowMs: number): Promise<{ ok: boolean; message: string; outcome?: UpsertOutcome; count?: number }> {
  const startedAt = new Date(nowMs).toISOString();
  const record = (status: string, error: string, count: number, failures: number) =>
    db.prepare("UPDATE event_sources SET last_synced_at=?, last_status=?, last_error=?, last_event_count=?, consecutive_failures=? WHERE id=?").bind(startedAt, status, error.slice(0, 300), count, failures, source.id).run();
  try {
    if (!safeHttpsUrl(source.url)) throw new Error("Source URL is not a public HTTPS address.");
    const response = await fetchImpl(source.url, { signal: AbortSignal.timeout(12000), headers: { accept: source.kind === "ics" ? "text/calendar, text/plain" : "application/json", "user-agent": "HangOwler-Events-Sync/1.0 (+https://hangowler.com)" } });
    if (!response.ok) throw new Error("Feed returned HTTP " + response.status);
    const text = await response.text();
    if (text.length > MAX_FEED_BYTES) throw new Error("Feed is larger than the 1.5 MB limit.");
    const fallback = { city: source.default_city, category: source.default_category };
    const parsed = source.kind === "ics" ? parseIcs(text, fallback) : parseJsonFeed(JSON.parse(text), fallback);
    // A feed that suddenly parses to zero events is far more likely to be broken than empty;
    // keep existing listings instead of hiding everything it published.
    if (parsed.length === 0) { await record("empty", "Feed parsed but contained no events; existing listings were kept.", 0, source.consecutive_failures); return { ok: true, message: "empty", count: 0 }; }
    const outcome = await upsertFeedEvents(db, source, parsed, startedAt);
    await markMissingFeedEvents(db, source.id, startedAt);
    await record("ok", "", parsed.length, 0);
    return { ok: true, message: "ok", outcome, count: parsed.length };
  } catch (cause) {
    const message = cause instanceof Error ? cause.message : "Unknown sync error";
    await record("error", message, 0, source.consecutive_failures + 1);
    return { ok: false, message };
  }
}

const SYNC_INTERVAL_MS = 30 * 60 * 1000;
/** Cron entry point: syncs the few sources that are due, oldest first, and expires finished events. */
export async function runScheduledEventSync(db: EventDb, fetchImpl: FetchLike, nowMs: number, limit = 3): Promise<{ synced: number; failed: number }> {
  await expireFinishedEvents(db, nowMs);
  const dueBefore = new Date(nowMs - SYNC_INTERVAL_MS).toISOString();
  const due = await db.prepare("SELECT id,name,kind,url,enabled,default_city,default_category,trusted,last_synced_at,consecutive_failures FROM event_sources WHERE enabled=1 AND (last_synced_at IS NULL OR last_synced_at < ?) AND consecutive_failures < 20 ORDER BY COALESCE(last_synced_at,'') ASC LIMIT ?").bind(dueBefore, limit).all<EventSourceRow>();
  let synced = 0, failed = 0;
  for (const source of due.results) { const result = await syncEventSource(db, source, fetchImpl, nowMs); if (result.ok) synced++; else failed++; }
  return { synced, failed };
}

// ---------- organiser / member submissions ----------
export type SubmissionResult = { ok: true; event: NormalizedEvent } | { ok: false; error: string };
export function validateSubmission(input: Record<string, unknown> | null, nowMs: number): SubmissionResult {
  if (!input) return { ok: false, error: "Send the event details as JSON." };
  const title = clean(input.title, 120), venue = clean(input.venue, 160);
  if (title.length < 3) return { ok: false, error: "Enter the event name (at least 3 characters)." };
  if (venue.length < 2) return { ok: false, error: "Enter the venue." };
  const startMs = typeof input.startsAt === "string" ? Date.parse(input.startsAt) : NaN;
  if (!Number.isFinite(startMs)) return { ok: false, error: "Choose a valid start date and time." };
  if (startMs <= nowMs) return { ok: false, error: "Event date and time must be in the future." };
  if (startMs > nowMs + 2 * 365 * DAY_MS) return { ok: false, error: "Event date is too far in the future." };
  const endMs = typeof input.endsAt === "string" && input.endsAt ? Date.parse(input.endsAt) : NaN;
  if (typeof input.endsAt === "string" && input.endsAt && (!Number.isFinite(endMs) || endMs <= startMs)) return { ok: false, error: "The end time must be after the start time." };
  const rawTicket = typeof input.ticketUrl === "string" ? input.ticketUrl.trim() : "";
  const ticketUrl = safeHttpsUrl(rawTicket);
  if (rawTicket && !ticketUrl) return { ok: false, error: "Ticket and organiser links must be public HTTPS addresses." };
  const rawImage = typeof input.coverImageUrl === "string" ? input.coverImageUrl.trim() : "";
  const coverImageUrl = safeHttpsUrl(rawImage);
  if (rawImage && !coverImageUrl) return { ok: false, error: "The cover image must be a public HTTPS link." };
  const latitude = finiteCoordinate(input.latitude, 90), longitude = finiteCoordinate(input.longitude, 180);
  if ((latitude === null) !== (longitude === null)) return { ok: false, error: "Send both latitude and longitude, or neither." };
  const description = cleanMultiline(input.description, 4000);
  const startsAt = new Date(startMs).toISOString();
  return { ok: true, event: {
    externalId: "", title, description, coverImageUrl, startsAt, endsAt: Number.isFinite(endMs) ? new Date(endMs).toISOString() : null,
    venue, address: clean(input.address, 200), city: clean(input.city, 80) || "Tanzania", latitude, longitude,
    organizerName: clean(input.organizerName, 120), organizerUrl: safeHttpsUrl(input.organizerUrl),
    category: classifyCategory(title, description, clean(input.category, 40)), ticketUrl, priceLabel: clean(input.priceLabel, 80), status: "scheduled"
  } };
}

// ---------- public shape ----------
export interface EventRow {
  id: string; title: string; description: string; cover_image_url: string; starts_at: string; ends_at: string | null; time_label: string;
  venue: string; address: string; city: string; latitude: number | null; longitude: number | null; organizer_name: string; organizer_url: string;
  category: string; ticket_url: string; price_label: string; source_type: string; source_name: string; source_url: string; status: string; verification: string;
  verified_at: string | null; updated_at: string;
}
export const EVENT_COLUMNS = "id,title,description,cover_image_url,starts_at,ends_at,time_label,venue,address,city,latitude,longitude,organizer_name,organizer_url,category,ticket_url,price_label,source_type,source_name,source_url,status,verification,verified_at,updated_at";

/**
 * Events created on the platform get UUIDs, but listings backfilled from the earlier Discovery tables keep the
 * readable ids they already had (for example "event_wabunifu_3"). Every event route must accept both, otherwise
 * opening, ticketing or moderating a backfilled event returns "route not found".
 */
export const EVENT_ID_PATTERN = "[A-Za-z0-9_-]{1,80}";
/** Event path segments that are routes of their own and must never be read as an event id. */
export const RESERVED_EVENT_SEGMENTS: ReadonlySet<string> = new Set(["sources", "sync"]);
const UUID_PATTERN = /^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$/i;
/** UUIDs are stored lower-case; readable legacy ids are stored exactly as written and must not be changed. */
export function normalizeEventId(raw: string): string {
  return UUID_PATTERN.test(raw) ? raw.toLowerCase() : raw;
}

/**
 * What the app is told about an event's verification. The database keeps "unverified" until a moderator confirms an
 * event with its organiser. A listing taken from a named public source (or a synced feed) is attributed, though not
 * organiser-confirmed, so it is reported as "source_listed" and is never shown as verified. Anonymous community or
 * organiser submissions stay "unverified".
 */
export function publicVerification(row: Pick<EventRow, "verification" | "source_type">): string {
  if (row.verification === "unverified" && (row.source_type === "listing" || row.source_type === "feed")) return "source_listed";
  return row.verification;
}

export function publicEvent(row: EventRow) {
  return {
    id: row.id, title: row.title, description: row.description, coverImageUrl: row.cover_image_url || null,
    startsAt: row.starts_at, endsAt: row.ends_at, timeLabel: row.time_label || null,
    venue: row.venue, address: row.address, city: row.city,
    location: row.latitude !== null && row.longitude !== null ? { latitude: row.latitude, longitude: row.longitude } : null,
    organizer: { name: row.organizer_name || row.source_name || null, url: row.organizer_url || null },
    category: row.category, ticket: { url: row.ticket_url || null, priceLabel: row.price_label || null },
    status: row.status, verification: publicVerification(row), verifiedAt: row.verified_at,
    source: { type: row.source_type, name: row.source_name || null, url: row.source_url || null },
    updatedAt: row.updated_at
  };
}
