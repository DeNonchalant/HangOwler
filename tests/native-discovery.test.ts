import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const main = readFileSync(new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/MainActivity.kt", import.meta.url), "utf8");
const api = readFileSync(new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/HangOwlerApi.kt", import.meta.url), "utf8");
const worker = readFileSync(new URL("../worker/index.ts", import.meta.url), "utf8");

test("NativeBeta Discovery no longer presents fabricated sample venues or live check-in counts", () => {
  const start = main.indexOf("private fun DiscoverPanel(onOpenEvents: () -> Unit)");
  const end = main.indexOf("private fun EventsPanel(api: HangOwlerApi)", start);
  const panel = main.slice(start, end);
  assert.ok(start >= 0 && end > start);
  assert.match(main, /Destination\.Discover -> DiscoverPanel\(onOpenEvents = \{ selected = Destination\.Events \}\)/);
  assert.doesNotMatch(panel, /Moonlight Café|Night Owl Lounge|Pixel Arcade|12 owls|28 owls|Sample venue cards/);
  assert.match(panel, /Verified venue listings and live check-ins are not connected yet/);
});

test("NativeBeta Events loads community events and opens original Otapp ticket links", () => {
  assert.match(main, /Destination\.Events -> EventsPanel\(api\)/);
  assert.match(main, /api\.discoveryEvents\(\)/);
  assert.match(main, /api\.shareDiscoveryEvent\(title, venue, startsAt, ticketUrl\)/);
  assert.match(main, /openLink\(event\.optString\("ticket_url"\)\)/);
  assert.match(api, /request\("\/api\/discovery\/events"\)/);
  assert.match(api, /request\("\/api\/discovery\/events", "POST"/);
  assert.match(worker, /Only secure Otapp event links are accepted/);
  assert.match(worker, /Event date and time must be in the future/);
  assert.match(main, /SimpleDateFormat\("yyyy-MM-dd'T'HH:mm:ss.SSSX"/);
  assert.doesNotMatch(main, /java\.time\.Instant/);
});
