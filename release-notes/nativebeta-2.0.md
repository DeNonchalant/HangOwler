# HangOwler NativeBeta 2.0

- Ship the native Android app through the verified in-app Orion updater.
- Keep HangOwler App Lock independent of the phone screen lock, with six-digit PIN and password setup, confirmation, and unlock options.
- Keep screen-off relocking enabled independently of the Android device lock.
- Include the Device section for reviewing active sessions and signing out other devices.
- Provide Wi-Fi-only and Wi-Fi + mobile data download choices in Update Center.
- Verify the signed APK package, version, SHA-256 digest, and signing certificate before Android installation.
- Keep the existing NativeBeta application identity and signing certificate for in-place upgrades.
- Populate Events with 60 curated public listings across Tanzania from 19–31 December 2026, with city/category filters, date and time labels, price guidance, source attribution, and original event-detail links.
- Keep third-party ticketing branding out of HangOwler’s Events experience; event organisers retain their original event pages and booking links.
- Deploy the public event API and database catalog before the NativeBeta in-app release so the installed app can load the December listings.

The native App Lock setup and unlock surfaces follow the selected HangOwler light/dark palette. Update Center and the in-app install prompt share the saved download-network preference. This release is built and published only after Android compilation, unit tests, and signing-certificate verification succeed.

## Latest fixes

- Calls screen refreshed with clearer active-call controls, rounded call-start and call-history cards, and readable white text on the red End call action in dark mode.
- Chat media previews, message deletion, failed-send draft recovery, and message sending responsiveness improved.

- Added an in-chat photo preview so sent images can be opened without leaving the conversation.
- Deleted messages are removed from chat history and no longer leave an “Attachment” placeholder behind.
- Text messages appear immediately while sending, then reconcile with the server response to reduce perceived chat delay.
- Incoming-message notifications and Sound Preview now use the same responsive Owl Hoot sound.

- Events open reliably and no longer close themselves; listed events are labelled as source-listed rather than unverified.
- Discovery map loads places more reliably and keeps pins and popups stable while you pan.
- The app stays usable when the connection drops: it keeps your chats on screen, shows a Reconnecting strip and retries automatically.
- Cleaner chat screen: spaced call buttons, a simpler message box, and a compact long-press menu with a single row of reactions.
- Discovery map no longer depends on a download from the internet to appear; Orion-style cards for Discovery and Events.
- Redesigned Chats header and search, a single flat chat menu, a clearer Schedule message option, offline file uploads that wait and continue in the background, and a refreshed Contacts screen.
- Clearer startup screen, settings divided into separate cards, a readable version badge in dark mode, a single Settings entry on Profile, and Remove my reaction shown only when a message has reactions.
- Redesigned Calls screen with a clearer active-call card, readable controls and End call button in dark mode, and card-style Start a call and Call history lists.
- Smoother chat: pictures preview inline, deleted messages disappear completely, messages send and arrive faster, and the owl hoot plays without delay.

- Faster, smoother app: connections are reused, account and chats load together, tabs switch with a quick fade.
- Events filters moved into one Filters sheet; Profile, Chats list and Contacts simplified (long-press a chat for Favorite, Folder, Archive).
