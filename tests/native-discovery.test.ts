import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const main = readFileSync(new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/MainActivity.kt", import.meta.url), "utf8");
const api = readFileSync(new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/HangOwlerApi.kt", import.meta.url), "utf8");
const map = readFileSync(new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/DiscoveryMapPanel.kt", import.meta.url), "utf8");
const worker = readFileSync(new URL("../worker/index.ts", import.meta.url), "utf8");

test("NativeBeta Discovery uses a real interactive OpenStreetMap map", () => {
  assert.match(main, /Destination\.Discover -> DiscoveryMapPanel\(api = api/);
  assert.match(map, /L\.map\('map'/);
  assert.match(map, /tile\.openstreetmap\.org/);
  assert.match(map, /cdn\.jsdelivr\.net\/npm\/leaflet/);
  assert.match(map, /tile\.openstreetmap\.de/);
  assert.match(map, /Map imagery is temporarily unavailable/);
  assert.match(map, /OpenStreetMap contributors/);
  assert.match(map, /DiscoveryCategory\("hotspots", "Hotspots"\)/);
  assert.match(map, /DiscoveryCategory\("events"/);
  assert.match(map, /DiscoveryCategory\("nightlife"/);
  assert.match(map, /DiscoveryCategory\("beaches"/);
  assert.match(map, /DiscoveryCategory\("cinema"/);
  assert.match(map, /DiscoveryCategory\("games"/);
  assert.match(map, /DiscoveryCategory\("food"/);
  assert.match(map, /window\.setCategory=function\(value\)/);
  assert.match(map, /selectedCategory===\x27hotspots\x27\?\[\x27nightlife\x27,\x27food\x27,\x27games\x27,\x27activities\x27\]/);
  assert.match(map, /LaunchedEffect\(refreshKey\)/);
  assert.match(map, /val placesRequest = async \{ runCatching \{ api\.discoveryPlaces/);
  assert.match(map, /val eventsRequest = async \{ runCatching \{ api\.discoveryEvents/);
  assert.match(map, /val hotspotsRequest = async \{ runCatching \{ api\.discoveryHotspots/);
  assert.match(map, /Keep the last successful map visible during temporary upstream failures/);
  assert.match(map, /verticalScroll\(rememberScrollState\(\)\)/);
  assert.match(map, /height\(320\.dp\)/);
  assert.match(map, /eventsError/);
  assert.match(map, /hotspotsError/);
  assert.match(map, /api\.discoveryPlaces\(center\.first, center\.second, 7000, "all"\)/);
  assert.match(map, /window\.setCategory && window\.setCategory\(/);
  assert.match(map, /api\.discoveryPlaces\(/);
  assert.match(map, /RequestMultiplePermissions\(\)/);
  assert.match(map, /window\.setCenter/);
  assert.match(map, /window\.setEvents/);
  assert.match(map, /matchingEvents/);
  assert.match(map, /api\.discoveryEvents\(\)/);
  assert.match(map, /Use my location/);
  assert.match(api, /\/api\/discovery\/places\?/);
});

test("Discovery places endpoint uses authenticated live OSM data and validates map bounds", () => {
  assert.match(worker, /\/api\/discovery\/places/);
  assert.match(worker, /overpass-api\.de\/api\/interpreter/);
  assert.match(worker, /overpass\.kumi\.systems\/api\/interpreter/);
  assert.match(worker, /overpass\.private\.coffee\/api\/interpreter/);
  assert.match(worker, /OpenStreetMap contributors/);
  assert.match(worker, /radiusRaw < 500 \|\| radiusRaw > 15000/);
  assert.match(worker, /allowedCategories/);
  assert.match(worker, /category === "hotspots"/);
  assert.match(worker, /\/api\/discovery\/checkins/);
  assert.match(worker, /INSERT INTO discovery_checkins/);
  assert.match(worker, /2 \* 60 \* 60 \* 1000/);
  assert.match(api, /discoveryHotspots\(/);
  assert.match(api, /checkInDiscoveryPlace\(/);
  assert.match(map, /HangOwler\.checkIn/);
  assert.match(map, /I’m here · Check in/);

  assert.match(worker, /all\.findIndex\(candidate => candidate\.id === place\.id\)/);
  assert.match(worker, /"nightlife","food","games","activities"/);
  assert.match(worker, /if \(!user\) return error\("Sign in to use Discovery\.", 401\)/);
});

test("NativeBeta Events shows curated public listings, filters them and opens original source links", () => {
  const start = main.indexOf("private fun EventsPanel(api: HangOwlerApi)");
  const end = main.indexOf("private fun ProfilePanel(", start);
  const panel = main.slice(start, end);
  assert.ok(start >= 0 && end > start);
  assert.match(main, /Destination\.Events -> EventsPanel\(api\)/);
  assert.match(panel, /api\.discoveryEvents\(\)/);
  assert.match(panel, /api\.shareDiscoveryEvent\(title, venue, startsAt, ticketUrl\)/);
  assert.match(panel, /openLink\(event\.optString\("ticket_url"\)\)/);
  assert.match(panel, /selectedEvent/);
  assert.match(panel, /Dialog\(onDismissRequest = \{ selectedEvent = null \}\)/);
  assert.match(panel, /EVENT DETAILS/);
  assert.match(panel, /selectedCity/);
  assert.match(panel, /selectedCategory/);
  assert.match(panel, /price_label/);
  assert.match(panel, /source_name/);
  assert.match(panel, /time_label/);
  assert.doesNotMatch(panel, /Otapp/);
  assert.match(panel, /"yyyy-MM-dd'T'HH:mm:ss.SSSX"/);
  assert.doesNotMatch(panel, /java\.time\.Instant/);
  assert.match(api, /request\("\/api\/discovery\/events"\)/);
  assert.match(api, /request\("\/api\/discovery\/events", "POST"/);
  assert.match(worker, /Only secure HTTPS event and organiser links are accepted/);
  assert.match(worker, /public_discovery_events/);
  assert.match(worker, /source_url AS ticket_url/);
  assert.match(worker, /Event date and time must be in the future/);
});

test("Public event migration seeds dated Tanzania listings with original source links", () => {
  const migration = readFileSync(new URL("../migrations/0037_public_discovery_events.sql", import.meta.url), "utf8");
  assert.match(migration, /CREATE TABLE IF NOT EXISTS public_discovery_events/);
  assert.match(migration, /2026-12-19T/);
  assert.match(migration, /2026-12-31T/);
  assert.match(migration, /New Year’s Eve Full Moon Party/);
  assert.match(migration, /Nyash Festival TZ Season 2/);
  assert.match(migration, /source_url TEXT NOT NULL/);
  assert.match(migration, /Moe Space Global/);
  assert.match(migration, /Wapi2Go/);
});
