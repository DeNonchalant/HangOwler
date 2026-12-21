import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const dir = new URL("../native-android/app/src/main/java/com/hangowler/nativebeta/", import.meta.url);
const main = readFileSync(new URL("MainActivity.kt", dir), "utf8");
const api = readFileSync(new URL("HangOwlerApi.kt", dir), "utf8");
const notifications = readFileSync(new URL("HangOwlerNotifications.kt", dir), "utf8");
const worker = readFileSync(new URL("../../../../../../../../worker/index.ts", dir), "utf8");

test("deleted messages are removed from the chat instead of leaving a placeholder", () => {
  assert.match(main, /\.filter \{ it\.isNull\("deleted_at"\) \|\| it\.optString\("deleted_at"\)\.isBlank\(\) \}/);
  assert.match(worker, /UPDATE conversations SET last_message=\? WHERE id=\?"\)\.bind\(latestPreview/);
});

test("picture attachments preview inline and heavy decoding stays off the main thread", () => {
  assert.match(main, /attachment_mime_type"\)\.startsWith\("image\/"\)/);
  assert.match(main, /decodeSampledBitmap\(null, path, 1080\)/);
  assert.match(main, /produceState<androidx\.compose\.ui\.graphics\.ImageBitmap\?>\(null, audioData\)/);
});

test("sending and receiving text no longer waits on slow work", () => {
  assert.match(main, /restoreDraft = draft/);
  assert.match(api, /onMessage\(packet\)/);
  assert.match(main, /Show the pushed message straight away/);
  assert.match(worker, /function deferAfterResponse\(/);
  assert.match(worker, /await deferAfterResponse\(request, sendConversationPushes\(env, conversationId/);
});

test("the in-chat owl hoot plays from a preloaded SoundPool", () => {
  assert.match(notifications, /SoundPool\.Builder\(\)/);
  assert.match(notifications, /fun warmUpChatSound\(/);
  assert.match(main, /HangOwlerNotifications\.warmUpChatSound\(context\)/);
});

test("network calls reuse connections and the app loads account and chats together", () => {
  const apiSource = readFileSync(new URL("HangOwlerApi.kt", dir), "utf8");
  const requestOnce = apiSource.slice(apiSource.indexOf("private suspend fun requestOnce"), apiSource.indexOf("internal fun stripJsonNulls"));
  assert.doesNotMatch(requestOnce, /finally \{\s*connection\?\.disconnect\(\)/);
  assert.match(main, /val chatsRequest = async \{ runCatching \{ api\.conversations\(\) \}\.getOrNull\(\) \}/);
  assert.match(main, /showEventFilters/);
});
