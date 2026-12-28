# QueueFlow

QueueFlow is an Android queue management MVP for customers and staff. Customers discover branches, join a service queue, check in and track their turn. Staff open or close queues and call, recall, skip, serve and complete tokens. The app ships with local data and needs no Firebase project, API key or paid service.

## Build

Use JDK 17 and Android SDK 36. In Android Studio select JDK 17 as the Gradle JDK. Copy `local.properties.example` to `local.properties` and set your SDK path, or set `ANDROID_HOME`.

```sh
./gradlew :domain:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The installable APK is `app/build/outputs/apk/debug/app-debug.apk`. Run `./gradlew :app:connectedDebugAndroidTest` with an API 36 emulator to execute the repository and Compose UI tests. CI runs the domain tests, app unit tests, Android Lint and debug build.

## Architecture

```text
:app (single activity, Navigation Compose)
├── feature/auth, feature/branches, feature/queue, feature/staff
│   └── ViewModels: immutable UiState, typed UiAction, one-time UiEffect
├── app: navigation, role selector, settings
├── data: Room queue, seeded branches, demo auth, realtime, notifications, check-in
└── di: Hilt bindings
          │
          ▼
:domain (pure Kotlin)
├── branch/auth/queue models and repository contracts
└── ETA and token-transition rules
```

Room is the local source of truth for tokens and their timelines. A unique active-slot index and Room transactions enforce one active token per customer/branch/service, stable idempotency keys, serialized staff actions and monotonically increasing token versions. The in-process event source rejects stale versions; Room flows update customer and staff screens immediately. The last-known token and history survive app process restart. DataStore stores the dark-theme choice. Coroutines and Flow connect repositories to ViewModels. WorkManager is available as a dependency for future background sync, but this local-only demo does not schedule network work.

## Demo accounts and controls

- Email: `demo@queueflow.app`
- Password: `demo1234`
- Choose **Customer** or **Staff** after signing in. Both roles use this local account.
- Staff can add sample customers. **Settings → Demo control mode** switches roles in the same app session; use it to show customer updates after staff actions.
- Check-in codes: `central` for Central Clinic and `north` for North Service Centre. Diagnostics requires check-in before staff can call a token.
- **Settings → Demo offline mode** shows the offline indicator while retaining Room-backed tokens.
- **Settings → Dark theme** persists across restarts. English and Hindi strings follow the device language.

## Demo script (about 90 seconds)

1. Launch the app, tap **Get started**, enter the demo credentials and choose **Customer**.
2. Open **Central Clinic → General consultation**, review the estimate, confirm join, and show the active token, position, ETA and timeline.
3. Open **Check in** and scan a QR code containing `queueflow://branch/central`, or enter `central` manually. Show the checked-in status.
4. Open **Settings**, switch to **Staff**, add a sample customer and use **Call next**. Demonstrate **Recall**, **Start service** and **Complete**. Use **Skip** and **Return to queue** on another sample token if time permits.
5. Switch back to **Customer** to show the updated token and history. Toggle demo offline mode and dark theme.

## Tests

- Domain unit tests: ETA and allowed token transitions.
- App unit tests: demo sign-in, token mapping and stale realtime events.
- Android repository tests: duplicate join, Room restoration, call-next eligibility and cached offline display.
- Compose UI tests: customer joins a queue; staff adds a demo customer and calls next.

## Screenshots and release assets

Add captures before publishing a portfolio release:

- `docs/screenshots/01-splash.png`
- `docs/screenshots/02-login.png`
- `docs/screenshots/03-branches.png`
- `docs/screenshots/04-active-token.png`
- `docs/screenshots/05-staff.png`
- `docs/demo.mp4` (60–120 seconds)

A debug APK is built locally; no signed release APK or demo video is bundled.

## Intentional demo boundaries

Authentication, branches, realtime transport and notifications are local implementations behind replaceable interfaces. QR check-in uses Google Code Scanner through Google Play services; a device may need an initial scanner module download. The app requests no camera permission. Manual `central` or `north` entry remains available if scanning is cancelled or unavailable. QR payloads are `queueflow://branch/central` and `queueflow://branch/north`. Two separate app installations do not synchronize because there is no server. Staff branch-open state and demo offline mode are in-memory controls; token state is durable in Room. Offline mode simulates loss of network and retains cached data. FCM, production identity, cross-device locking, remote APIs, payments, video calls and a full admin portal are outside this MVP. English and Hindi resources are included; change the device language to select one. Signup is shown as a future feature rather than creating a production account.

## Next production integration

Implement the domain repository contracts against an authenticated backend with server-issued token numbers, idempotency keys and versioned queue events; add durable sync, camera scanning and push notifications. The server must serialize staff actions across devices.
