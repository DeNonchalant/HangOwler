import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import vm from "node:vm";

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

test("NativeBeta Events shows listings, filters them and uses safe in-app ticket checkout", () => {
  const start = main.indexOf("private fun EventsPanel(api: HangOwlerApi)");
  const end = main.indexOf("private fun ProfilePanel(", start);
  const panel = main.slice(start, end);
  assert.ok(start >= 0 && end > start);
  assert.match(main, /Destination\.Events -> EventsPanel\(api\)/);
  assert.match(panel, /api\.discoveryEvents\(\)/);
  assert.match(panel, /api\.shareDiscoveryEvent\(title, venue, startsAt, ticketUrl\)/);
  assert.match(panel, /appText\("Book tickets", activeAppLanguage\)/);
  assert.match(panel, /api\.eventTicketTypes\(eventId\)/);
  assert.match(panel, /ticketInventory/);
  assert.doesNotMatch(panel, /openLink\(event\.optString\("ticket_url"\)\)/);
  assert.match(panel, /selectedEvent/);
  assert.match(panel, /Dialog\(onDismissRequest = \{ selectedEvent = null \}\)/);
  assert.match(panel, /EVENT DETAILS/);
  assert.match(panel, /selectedCity/);
  assert.match(panel, /selectedCategory/);
  assert.match(panel, /price_label/);
  assert.match(panel, /source_name/);
  assert.match(panel, /"source_listed"/);
  assert.match(panel, /Source listed/);
  assert.match(worker, /verification: "source_listed"/);
  assert.match(worker, /verification: "unverified"/);
  assert.match(panel, /time_label/);
  assert.doesNotMatch(panel, /Otapp/);
  assert.match(panel, /"yyyy-MM-dd'T'HH:mm:ss.SSSX"/);
  assert.doesNotMatch(panel, /java\.time\.Instant/);
  assert.match(api, /request\("\/api\/discovery\/events"\)/);
  assert.match(api, /request\("\/api\/discovery\/events", "POST"/);
  assert.match(api, /\/tickets/);
  assert.match(worker, /event_ticket_types/);
  assert.match(worker, /quantity_remaining/);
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


// ---- Discovery map behaviour (the map page script is executed here against a stub Leaflet) ----

/** Pull the real page script out of the Kotlin source and run it with a recording stand-in for Leaflet. */
function loadDiscoveryMapPage() {
  const start = map.indexOf("<script>\nif(!window.L){");
  const end = map.indexOf("</script></body></html>");
  assert.ok(start > 0 && end > start, "map page script found in DiscoveryMapPanel.kt");
  const script = map.slice(start + "<script>".length, end).replaceAll("$latitude", "-5.726").replaceAll("$longitude", "39.298");
  const state = { setViewCalls: [] as number[][], clears: 0, live: () => group.items.length, opened: null as null | { latlng: number[] }, markers: [] as Array<{ latlng: number[]; handlers: Record<string, () => void> }>, mapHandlers: {} as Record<string, () => void> };
  const noop = () => undefined;
  const element = () => ({ style: {}, innerHTML: "", onclick: null as null | (() => void) });
  const tileLayer = { addTo() { return this; }, on() { return this; } };
  const group = {
    items: [] as unknown[],
    addTo() { return this; },
    clearLayers() {
      state.clears++;
      // Leaflet closes the popup of a removed marker and reports it as a popupclose on the map.
      if (state.opened && this.items.includes(state.opened)) { state.opened = null; state.mapHandlers.popupclose?.(); }
      this.items = [];
    }
  };
  const L = {
    map: () => ({
      setView(center: number[]) { state.setViewCalls.push(center); return this; },
      on(event: string, handler: () => void) { state.mapHandlers[event] = handler; },
      removeLayer: noop
    }),
    tileLayer: () => tileLayer,
    layerGroup: () => group,
    divIcon: (options: unknown) => options,
    marker(latlng: number[]) {
      const marker = {
        latlng, handlers: {} as Record<string, () => void>,
        addTo(target: typeof group) { target.items.push(marker); state.markers.push(marker); return marker; },
        bindPopup() { return marker; },
        on(event: string, handler: () => void) { marker.handlers[event] = handler; return marker; },
        openPopup() { state.opened = marker; marker.handlers.popupopen?.(); return marker; }
      };
      return marker;
    }
  };
  const context: Record<string, unknown> = { L, console, JSON, String, Number, Math };
  context.window = context;
  context.document = { getElementById: () => element(), querySelector: () => null };
  vm.createContext(context);
  vm.runInContext(script, context);
  return { window: context as unknown as Record<string, (...args: unknown[]) => void>, state };
}

const twoPlaces = JSON.stringify([
  { id: "node-1", name: "Beach Bar", category: "nightlife", latitude: -5.7, longitude: 39.3, address: "", website: "", openingHours: "" },
  { id: "node-2", name: "Cafe Zanzibar", category: "food", latitude: -5.71, longitude: 39.31, address: "", website: "", openingHours: "" }
]);

test("Discovery map page script runs and ignores pushes that change nothing", () => {
  const { window, state } = loadDiscoveryMapPage();
  assert.equal(state.setViewCalls.length, 1, "the map is centred once when it is created");
  window.setCenter(-5.726, 39.298);
  assert.equal(state.setViewCalls.length, 1, "re-sending the current centre does not snap the map back");
  window.setCenter(-6.8, 39.28);
  assert.equal(state.setViewCalls.length, 2, "a genuinely new centre (My location) moves the map");
  window.setCenter(-6.8, 39.28);
  assert.equal(state.setViewCalls.length, 2);

  window.setPlaces(twoPlaces);
  assert.equal(state.live(), 2, "one pin per place");
  const clearsAfterFirstRender = state.clears;
  window.setPlaces(twoPlaces);
  window.setEvents("[]");
  window.setEvents("[]");
  window.setHotspots("[]");
  window.setHotspots("[]");
  window.setCategory("all");
  assert.equal(state.clears, clearsAfterFirstRender + 2, "only the first events push and the first hotspots push rebuild pins; repeats and unchanged category do not");
  window.setCategory("nightlife");
  assert.equal(state.live(), 1, "switching to nightlife shows only the nightlife pin");
  const clearsAfterCategory = state.clears;
  window.setCategory("nightlife");
  assert.equal(state.clears, clearsAfterCategory, "the same category again does nothing");
});

test("Discovery map keeps the open popup through a data refresh and lets go once the person closes it", () => {
  const { window, state } = loadDiscoveryMapPage();
  const threePlaces = JSON.stringify([...JSON.parse(twoPlaces), { id: "node-3", name: "Dive Centre", category: "activities", latitude: -5.72, longitude: 39.32, address: "", website: "", openingHours: "" }]);
  const fourPlaces = JSON.stringify([...JSON.parse(threePlaces), { id: "node-4", name: "Night Market", category: "food", latitude: -5.73, longitude: 39.33, address: "", website: "", openingHours: "" }]);
  window.setPlaces(twoPlaces);
  const firstPin = state.markers[0];
  firstPin.handlers.popupopen?.();
  state.opened = firstPin; // the person tapped the first pin
  // Fresh data arrives while the popup is open (a refresh, or a check-in updating the hotspots).
  const clearsBefore = state.clears;
  window.setPlaces(threePlaces);
  assert.ok(state.clears > clearsBefore, "the pins really were rebuilt");
  assert.ok(state.opened, "the popup is reopened after pins are rebuilt");
  assert.equal(JSON.stringify(state.opened!.latlng), JSON.stringify([-5.7, 39.3]), "it is the same place's popup");
  window.setEvents(JSON.stringify([{ title: "Gig", venue: "Beach Bar", starts_at: "2026-12-20T18:00:00Z" }]));
  assert.ok(state.opened, "still open after events arrive");
  // The person dismisses the popup themselves; a later refresh must not pop it open again.
  state.opened = null;
  state.mapHandlers.popupclose?.();
  window.setPlaces(fourPlaces);
  assert.equal(state.opened, null, "a popup the person closed stays closed");
});

test("Discovery map keeps its gestures inside the scrolling page, drops the CORS tile requirement, and waits for slow place lookups", () => {
  assert.match(map, /import android\.view\.MotionEvent/);
  assert.match(map, /MotionEvent\.ACTION_DOWN, MotionEvent\.ACTION_MOVE -> touched\.parent\?\.requestDisallowInterceptTouchEvent\(true\)/);
  assert.match(map, /MotionEvent\.ACTION_UP, MotionEvent\.ACTION_CANCEL -> touched\.parent\?\.requestDisallowInterceptTouchEvent\(false\)/);
  assert.doesNotMatch(map, /crossOrigin:true/);
  const effect = map.slice(map.indexOf("LaunchedEffect(refreshKey)"));
  assert.ok(effect.indexOf("eventsRequest.await()") > 0 && effect.indexOf("eventsRequest.await()") < effect.indexOf("placesRequest.await()"), "events are applied before the slow places lookup");
  assert.ok(effect.indexOf("hotspotsRequest.await()") < effect.indexOf("placesRequest.await()"), "hotspots are applied before the slow places lookup");
  assert.match(api, /suspend fun discoveryPlaces\([^)]*\): ApiResult \{[^]*?readTimeoutMs = 35_000/);
  assert.match(api, /readTimeoutMs: Int = 15_000/);
  assert.match(api, /readTimeout = readTimeoutMs/);
  assert.match(api, /requestOnce\(path, method, payload, sessionCookie, readTimeoutMs\)/);
});

test("Discovery map bundles Leaflet into the APK and uses Orion-style selection cards", () => {
  const workflow = readFileSync(new URL("../.github/workflows/native-android-preview.yml", import.meta.url), "utf8");
  assert.match(workflow, /npm pack leaflet@1\.9\.4/);
  assert.match(workflow, /app\/src\/main\/assets\/leaflet/);
  assert.match(map, /withBundledLeaflet\(discoveryMapHtml\(/);
  assert.match(map, /readAsset\(ctx, "leaflet\/leaflet\.js"\)/);
  assert.match(map, /fun OrionSelectCard\(/);
  for (const title of ["Trending Nearby", "Happening Right Now", "Active Hotspots", "Curated Late Night Guide"]) {
    assert.match(map, new RegExp(`OrionSelectCard\\(\\s+title = appText\\("${title}"`));
  }
  assert.match(main, /OrionSelectCard\(\s+title = appText\(label, activeAppLanguage\)/);
});
