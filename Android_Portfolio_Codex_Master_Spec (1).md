# Android Portfolio and Compose Projects — Codex Master Specification

## 1. Objective

Build a professional Android portfolio for Mohammad Sajjad, a Senior Android Engineer, around three original, real-world applications:

1. **QueueFlow** — real-time digital queue management.
2. **FieldLink** — offline-first field-service and equipment diagnostics.
3. **LocalKart** — hyperlocal multi-vendor commerce.

All Android user interfaces must be written with **Kotlin and Jetpack Compose**. Do not build XML layouts. Each repository must compile independently, have a controlled MVP scope, include automated tests, and be understandable during a technical interview.

The projects must use original code and synthetic data. Do not copy employer or client source code, endpoints, credentials, designs, screenshots, logs, domain rules, or internal documentation.

## 2. Recommended Build Order

| Priority | Project | Purpose | MVP effort at 8–10 hours/week |
| --- | --- | --- | --- |
| 1 | QueueFlow | Fastest complete demonstration of real-time state and multi-role workflows | 5–7 weeks |
| 2 | LocalKart | Strong commercial app demonstrating catalogue, cart, checkout and order consistency | 7–10 weeks |
| 3 | FieldLink | Advanced specialist project demonstrating offline sync, background work and BLE | 8–12 weeks |
| 4 | Portfolio site | Present projects, case studies, résumé, demos and contact information | 1 week after first app |

Do not start all three applications at once. Complete and publish QueueFlow before starting LocalKart, then build FieldLink.

## 3. Shared Android Engineering Standard

### 3.1 Required technology

- Kotlin using the latest stable version compatible with the selected stable Android Gradle Plugin.
- Jetpack Compose with Material 3.
- Gradle Kotlin DSL and version catalog.
- Minimum SDK 26 unless a dependency requires a higher version.
- Target and compile SDK set to the latest stable SDK installed in the build environment.
- Single-activity architecture and Navigation Compose.
- Coroutines, Flow and StateFlow.
- Hilt for dependency injection.
- Retrofit and OkHttp for HTTP APIs.
- Kotlinx Serialization for JSON unless a project documents a reason to use Moshi.
- Room for local persistence.
- DataStore for preferences and small settings.
- WorkManager for durable background jobs.
- Coil for image loading.
- Firebase Cloud Messaging only when notifications are implemented.
- WebSockets or Firebase for genuinely real-time data, hidden behind an interface so the provider can be replaced.
- JUnit, Kotlin coroutine test utilities, MockWebServer, Room tests and Compose UI tests.
- Detekt or Android Lint, plus ktlint if it can be configured without destabilizing the build.
- GitHub Actions for build, lint and unit tests.

Do not add a library merely to make the dependency list look impressive. Prefer AndroidX and small abstractions owned by the project.

### 3.2 Architecture

Use pragmatic Clean Architecture with unidirectional data flow:

```text
Compose UI -> ViewModel -> Use cases -> Repository interface
                                      -> Local data source
                                      -> Remote data source
                                      -> Realtime data source
```

Each screen exposes an immutable `UiState`, receives typed `UiAction` events and emits one-time `UiEffect` events where necessary. Avoid generic base ViewModels, generic base fragments and unnecessary abstraction layers.

Recommended modules for the mature project:

```text
app
core:model
core:designsystem
core:ui
core:network
core:database
core:datastore
core:common
core:testing
feature:auth
feature:<domain-feature>
sync
```

Start an MVP with fewer modules if this keeps the project buildable. Split modules only at clear ownership and dependency boundaries.

### 3.3 UI and accessibility

- Compose only; no XML screen layouts.
- Support light and dark themes.
- Use adaptive layouts for compact and expanded widths where valuable.
- Include loading, content, empty, offline and error states.
- Prevent duplicate actions while an operation is in progress.
- Add content descriptions to meaningful icons and images.
- Use minimum touch-target sizes and readable contrast.
- Put user-visible text in string resources.
- Include at least English and one sample secondary locale.
- Use realistic synthetic content; avoid `Lorem ipsum` in screenshots.

### 3.4 Security and privacy

- Never commit secrets. Provide `.env.example`, `local.properties.example`, or documented Gradle properties.
- Store session tokens using an appropriate encrypted mechanism.
- Validate all server-controlled values.
- Avoid logging access tokens, personal data, precise location or payment information.
- Use test-mode payment credentials only.
- Explain demo limitations in the README.

### 3.5 Definition of done for every repository

- A fresh clone builds with documented commands.
- Debug APK can be produced without private credentials, using a fake or demo data source.
- Core user journey works end to end.
- Offline, empty, loading and failure states are visible and testable.
- Unit tests cover important business rules.
- At least one critical flow has a Compose UI test.
- Static analysis and unit tests run in CI.
- README contains purpose, screenshots, demo credentials, architecture, module graph, setup, trade-offs and roadmap.
- Include a 60–120 second demo video and a release APK when publishing.
- No employer/client material is included.

## 4. Project One — QueueFlow

### 4.1 Product statement

QueueFlow replaces physical waiting lines with digital tokens for clinics, diagnostic centres, salons, banks and service counters. Customers can join remotely and see their live position; staff can operate the queue from the same app using a staff role.

### 4.2 Users and roles

- **Customer:** discovers a service location, joins a queue, checks in and monitors progress.
- **Staff:** opens/closes a queue, calls the next token, recalls, skips and completes service.
- **Demo administrator:** seeds branches and service counters. A full admin portal is outside the MVP.

### 4.3 MVP user stories

1. As a customer, I can sign in with a demo account.
2. I can browse service locations and their current waiting estimates.
3. I can join one active queue and receive a unique token.
4. I can see my live position and estimated waiting time.
5. I can cancel my token before service begins.
6. I can scan a branch QR code to confirm arrival.
7. I receive an in-app alert when two tokens remain before mine.
8. As staff, I can open the active queue and call the next token.
9. I can recall, skip or complete the current token.
10. Customer state updates immediately when staff changes the queue.
11. The most recent queue state remains visible during a temporary network outage.

### 4.4 Screens

1. Splash/session restoration.
2. Login and demo-role selector.
3. Customer home with nearby or seeded branches.
4. Branch details with services and wait estimates.
5. Join-queue confirmation.
6. Active token with position, ETA and status timeline.
7. QR scanner/check-in.
8. Customer queue history.
9. Staff queue dashboard.
10. Staff token-control bottom sheet/dialog.
11. Settings, theme and language.

### 4.5 Core business rules

- A customer can have only one active token per branch and service.
- A token number is generated on the server and must be idempotent.
- Repeated join requests with the same idempotency key return the existing token.
- Only checked-in or remotely eligible tokens can be called, depending on service configuration.
- Staff actions are serialized by the backend to prevent two staff devices calling different “next” tokens.
- Token status is one of `WAITING`, `CHECKED_IN`, `CALLED`, `SERVING`, `SKIPPED`, `COMPLETED`, `CANCELLED`.
- ETA is an estimate based on recent average service duration and people ahead; label it clearly as an estimate.
- Real-time events contain a monotonically increasing version. Ignore older events.

### 4.6 Suggested data models

```kotlin
data class Branch(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val isOpen: Boolean
)

data class ServiceQueue(
    val id: String,
    val branchId: String,
    val serviceName: String,
    val waitingCount: Int,
    val estimatedWaitMinutes: Int,
    val version: Long
)

data class QueueToken(
    val id: String,
    val queueId: String,
    val displayNumber: String,
    val position: Int,
    val status: TokenStatus,
    val checkedInAt: Instant?,
    val createdAt: Instant,
    val version: Long
)
```

### 4.7 Backend contract

The Android client must depend on interfaces and ship with a fake implementation. A small backend can later implement:

- `POST /auth/demo-login`
- `GET /branches`
- `GET /branches/{id}/queues`
- `POST /queues/{id}/tokens` with an idempotency key
- `GET /tokens/{id}`
- `POST /tokens/{id}/check-in`
- `POST /tokens/{id}/cancel`
- `GET /staff/queues/{id}`
- `POST /staff/queues/{id}/actions`
- `WS /realtime/queues/{id}`

### 4.8 Testing priorities

- ETA calculation.
- Token state-transition rules.
- Idempotent join behavior.
- Ignoring stale real-time events.
- Customer active-token ViewModel states.
- Staff “call next” UI flow.
- Offline cached-token display.

### 4.9 QueueFlow MVP acceptance criteria

- Two app instances can use customer and staff demo roles.
- The customer joins a queue and receives a token.
- Staff calls/serves/completes tokens.
- Customer UI updates without manual refresh.
- Duplicate join taps do not create duplicate tokens.
- Cached token remains available offline with a visible offline indicator.
- CI builds the app and runs tests.

### 4.10 Explicitly out of scope for MVP

- Payments.
- Video consultation.
- Full web administration portal.
- Complex appointment scheduling.
- Production identity verification.
- Multi-tenant billing.

## 5. Project Two — LocalKart

### 5.1 Product statement

LocalKart lets customers order from nearby independent shops while giving sellers live control of products, prices, inventory and order fulfilment. The project focuses on commerce correctness rather than copying a large marketplace UI.

### 5.2 Users and roles

- **Customer:** browses one store at a time, manages a cart, places an order and tracks fulfilment.
- **Seller:** maintains catalogue and inventory, accepts/rejects orders and updates status.
- Delivery-partner functionality is outside the MVP.

### 5.3 MVP user stories

1. Customer can browse seeded nearby stores.
2. Customer can browse paginated products by category.
3. Customer can search and filter products.
4. Customer can view product details and stock status.
5. Customer can add/update/remove cart items.
6. Cart is persisted locally and survives process death.
7. Cart contains products from only one store; switching stores requires confirmation.
8. Checkout revalidates price and stock.
9. Customer can select a saved address and cash on delivery or a fake test payment.
10. Repeated submission cannot create duplicate orders.
11. Seller receives the order and can accept, reject or propose an item replacement.
12. Customer sees live order status.
13. Seller can update stock and price.

### 5.4 Screens

**Customer mode**

1. Login/demo-role selector.
2. Store discovery.
3. Storefront with categories.
4. Search and filters.
5. Product details.
6. Cart.
7. Address selection/editing.
8. Checkout and order review.
9. Payment result or COD confirmation.
10. Order tracking and timeline.
11. Order history.
12. Profile/settings.

**Seller mode**

13. Seller dashboard.
14. Product and inventory list.
15. Add/edit product.
16. Incoming order details.
17. Fulfilment status controls.
18. Basic sales and low-stock summary.

### 5.5 Core business rules

- One cart belongs to exactly one store.
- Monetary values use integer minor units or `BigDecimal`; never `Double`.
- The server is authoritative for final price, discount, tax, delivery fee and stock.
- Checkout sends a client-generated idempotency key.
- An order is created only after server-side stock reservation succeeds.
- A payment retry must reuse the order/payment attempt rather than creating another order.
- Stock changes use versions or optimistic locking.
- Product availability can change between browsing and checkout; present a clear resolution screen.
- Order status is one of `PENDING`, `ACCEPTED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `REJECTED`, `CANCELLED`.
- The MVP supports one currency and one tax configuration, but the model must not hard-code formatted currency strings.

### 5.6 Suggested data models

```kotlin
data class Money(val minorUnits: Long, val currencyCode: String)

data class Product(
    val id: String,
    val storeId: String,
    val name: String,
    val description: String,
    val imageUrls: List<String>,
    val price: Money,
    val availableQuantity: Int,
    val version: Long
)

data class CartItem(
    val productId: String,
    val productVersion: Long,
    val quantity: Int,
    val lastKnownUnitPrice: Money
)

data class Order(
    val id: String,
    val storeId: String,
    val items: List<OrderItem>,
    val totals: OrderTotals,
    val status: OrderStatus,
    val createdAt: Instant,
    val version: Long
)
```

### 5.7 Backend contract

- `GET /stores`
- `GET /stores/{id}`
- `GET /stores/{id}/products?page=&query=&category=`
- `GET /products/{id}`
- `POST /checkout/validate`
- `POST /orders` with an idempotency key
- `GET /orders/{id}`
- `GET /orders`
- `WS /realtime/orders/{id}`
- `GET /seller/products`
- `POST /seller/products`
- `PATCH /seller/products/{id}` with expected version
- `GET /seller/orders`
- `POST /seller/orders/{id}/actions`

### 5.8 Android implementation notes

- Use Paging 3 for product listings.
- Persist cart and recent products with Room.
- Model checkout as a state machine; do not scatter Boolean flags across screens.
- Handle process death during checkout and payment return.
- Provide a fake payment provider by default. A real test-mode provider is an optional enhancement and must not be required to build.
- Real-time order updates must fall back to periodic refresh if the socket disconnects.
- Image upload for sellers may use a fake/local implementation in the initial MVP.

### 5.9 Testing priorities

- Money calculations and formatting.
- Single-store cart enforcement.
- Cart quantity limits.
- Checkout price/stock reconciliation.
- Idempotent order creation.
- Order-state transitions.
- Paging source behavior.
- Process-death restoration of the checkout state.
- Compose test for browse → cart → checkout.

### 5.10 LocalKart MVP acceptance criteria

- Customer browses stores and paginated products.
- Cart persists across app restart.
- Checkout detects a simulated stock or price change.
- A successful checkout creates exactly one order.
- Seller accepts the order and advances its status.
- Customer sees status updates in real time.
- App is fully demonstrable with fake data and no paid service.

### 5.11 Explicitly out of scope for MVP

- Delivery-partner application.
- Live courier GPS tracking.
- Chat.
- Returns and refund automation.
- Recommendation engine.
- Multi-seller cart.
- Production payment settlement.
- Full promotions engine.

## 6. Project Three — FieldLink

### 6.1 Product statement

FieldLink helps technicians receive assignments, work in low-connectivity areas, inspect equipment, collect evidence and synchronize service reports. It demonstrates reliable offline behavior and BLE diagnostics using simulated equipment.

### 6.2 Users and roles

- **Technician:** receives and completes field jobs.
- **Dispatcher:** represented by seeded/server-side assignments in the MVP.
- **Equipment simulator:** a small companion Android application or optional ESP32 peripheral that exposes a known BLE GATT service.

### 6.3 MVP user stories

1. Technician signs into a demo account.
2. Assigned jobs are downloaded and cached.
3. Technician opens job and customer/equipment details offline.
4. Technician starts travel/work and records timestamps.
5. Technician completes a checklist and adds notes.
6. Technician captures or selects evidence photos.
7. Technician scans for approved BLE equipment.
8. Technician connects, discovers the expected service and reads diagnostic values.
9. Technician completes the job while offline.
10. Work is queued and synchronized when connectivity returns.
11. Technician sees per-item sync state and retry errors.
12. A service report is generated from synchronized data.

### 6.4 Screens

1. Login/session restoration.
2. Job dashboard with today, pending and sync-failed counts.
3. Job list with filters.
4. Job details and status timeline.
5. Customer location/map handoff.
6. Checklist and notes.
7. Evidence capture/gallery.
8. BLE equipment scan.
9. Equipment connection and diagnostic readings.
10. Completion review.
11. Sync centre.
12. Service report.
13. Settings and permissions education.

### 6.5 Core business rules

- Server jobs are cached locally and local edits are recorded as operations in an outbox.
- UI reads from the database as the single source of truth.
- Each mutation has a stable operation ID for idempotent upload.
- WorkManager retries transient failures with backoff.
- Authentication or validation failures require user action and are not retried forever.
- A completed job becomes immutable except for a controlled correction flow outside the MVP.
- Conflict policy for the MVP: server controls assignment metadata; technician controls locally collected checklist, notes, readings and evidence until successful submission.
- Sync state is `SYNCED`, `PENDING`, `SYNCING`, `FAILED_RETRYABLE`, or `FAILED_REQUIRES_ACTION`.
- BLE devices are recognized by a known service UUID, not only by device name.
- The app must not silently reconnect after the user explicitly disconnects or forgets equipment.

### 6.6 BLE demo design

Build a separate, small Compose companion app named **FieldLink Equipment Simulator**:

- Advertises a documented service UUID.
- Exposes read/notify characteristics for temperature, voltage, runtime hours and error code.
- Exposes a writable pairing-code characteristic.
- Allows the demo operator to change values and trigger notifications.

FieldLink client flow:

```text
Permission check -> Scan -> Filter by service UUID -> Select device
-> Connect GATT -> Discover services -> Validate characteristics
-> Enter/submit demo pairing code -> Subscribe -> Read diagnostics
-> Save readings to job -> Graceful disconnect
```

Do not require Android system bonding for the MVP. Use an application-level demonstration PIN. Document that this is not production-grade device security.

### 6.7 Suggested data models

```kotlin
data class ServiceJob(
    val id: String,
    val customerName: String,
    val equipmentId: String,
    val scheduledAt: Instant,
    val status: JobStatus,
    val checklist: List<ChecklistItem>,
    val syncState: SyncState,
    val version: Long
)

data class DiagnosticReading(
    val jobId: String,
    val equipmentId: String,
    val temperatureCelsius: Double,
    val voltage: Double,
    val runtimeHours: Long,
    val errorCode: String?,
    val capturedAt: Instant
)

data class PendingOperation(
    val operationId: String,
    val aggregateId: String,
    val operationType: String,
    val payload: String,
    val attemptCount: Int,
    val nextAttemptAt: Instant?
)
```

### 6.8 Backend contract

- `POST /auth/demo-login`
- `GET /jobs?updatedAfter=`
- `GET /jobs/{id}`
- `POST /jobs/{id}/start` with operation ID
- `POST /jobs/{id}/evidence` with operation ID
- `POST /jobs/{id}/diagnostics` with operation ID
- `POST /jobs/{id}/complete` with operation ID
- `GET /jobs/{id}/report`

The project must ship with a fake backend/data source. A real lightweight backend is an enhancement, not a prerequisite for compiling the Android project.

### 6.9 Testing priorities

- Outbox creation and ordering.
- Retry classification and exponential backoff policy.
- Conflict-resolution rules.
- Job completion validation.
- BLE connection state reducer.
- Explicit disconnect/forget behavior.
- Parser for simulated diagnostic bytes.
- ViewModel offline and sync-error states.
- Compose test for job completion.

BLE hardware paths require instrumented/manual tests; business logic and parsers must still have JVM tests.

### 6.10 FieldLink MVP acceptance criteria

- Jobs can be downloaded, cached and opened offline.
- Checklist, notes and diagnostics persist locally.
- Completing offline creates pending operations.
- Returning online synchronizes operations exactly once.
- Simulator advertises and FieldLink discovers it by service UUID.
- FieldLink connects, reads values and reacts to a notification.
- Explicit forget/disconnect prevents automatic reconnection.
- Sync failures are visible and recoverable.

### 6.11 Explicitly out of scope for MVP

- Full dispatcher application.
- Production BLE cryptography or firmware updates.
- Continuous background location tracking.
- Payroll, invoicing and inventory management.
- Customer video calls or chat.
- Complex multi-user conflict editing.

## 7. Portfolio Website Specification

### 7.1 Purpose

Create a fast, responsive portfolio that positions Mohammad Sajjad as a Senior Android Engineer available for Android feature development, debugging, architecture, BLE, offline-first applications and technical consultation.

### 7.2 Required pages/sections

1. **Home:** concise positioning statement, primary skills and links to projects, résumé and contact.
2. **Projects:** cards for QueueFlow, LocalKart and FieldLink.
3. **Case study per completed project:** problem, users, constraints, architecture, difficult decisions, testing, screenshots, demo and source link.
4. **Experience:** sanitized professional responsibilities and measurable outcomes without confidential information.
5. **Services:** Android bug fixing, Compose features, API integration, BLE troubleshooting, architecture review and release support.
6. **About:** short professional biography.
7. **Contact:** email and professional profiles; avoid exposing a private phone number by default.

### 7.3 Project case-study template

Each project page must answer:

- What real problem does it solve?
- Who uses it?
- What constraints affected the design?
- What did Mohammad personally design and implement?
- How is state/data moved through the application?
- How are offline and failure scenarios handled?
- Which business rules have automated tests?
- What trade-offs were made to keep the MVP focused?
- What would be added for production?

### 7.4 Safe professional case studies

Professional experience may be summarized as:

- Diagnosed and resolved production Android defects using structured RCA.
- Worked on BLE connectivity, navigation, API integration and background behavior.
- Delivered localization and multi-region application changes.
- Supported testing, builds, releases and cross-functional issue resolution.
- Improved reliability using minimal, regression-conscious fixes.

Do not publish employer repositories, internal branch names, vehicle identifiers, API URLs, customer data, logs, screenshots or unreleased product details.

### 7.5 Visual direction

- Clean engineering-oriented visual style.
- Mobile-first and accessible.
- Use real application screenshots once available.
- Avoid fake testimonials and invented metrics.
- Include architecture diagrams only where they improve understanding.
- Use concise writing; recruiters should understand each project within one minute.

## 8. Repository Documentation Template

Every Android repository README should contain:

1. Product name and one-sentence purpose.
2. Demo GIF/video and 4–6 screenshots.
3. Problem and target users.
4. Key user flows.
5. Feature list and explicit MVP exclusions.
6. Architecture diagram.
7. Module/dependency diagram.
8. Offline and real-time behavior.
9. Technology choices with reasons.
10. Setup instructions and demo credentials.
11. Build, test and lint commands.
12. Test strategy.
13. Known limitations and trade-offs.
14. Roadmap.
15. Privacy/confidentiality statement.
16. License.

## 9. Git and Delivery Rules for Codex

- Work in small, reviewable phases.
- Before editing, inspect existing code, Gradle configuration and repository instructions.
- Keep the project compiling after each phase.
- Do not refactor unrelated code.
- Do not add all features in one commit.
- Use conventional commit messages such as `feat(queue): add active token state`.
- Never commit generated build outputs, secrets or local configuration.
- Add comments only when they explain a non-obvious decision or invariant.
- Run formatting, lint, unit tests and a debug build before claiming completion.
- If a requested dependency or SDK is unavailable, implement a buildable fake adapter and document the replacement point.
- Prefer minimal, production-reasoned implementation over speculative frameworks.

## 10. Codex Starter Prompt — Use for Each New Project

Copy this prompt into Codex after creating or opening the target repository:

```text
You are building [PROJECT_NAME], an original portfolio-quality Android application.

Read Android_Portfolio_Codex_Master_Spec.md and implement only the [PROJECT_NAME] MVP. All screens must use Kotlin and Jetpack Compose with Material 3. Do not create XML layouts. Use Gradle Kotlin DSL, a version catalog, Navigation Compose, Hilt, Coroutines/Flow, Room, Retrofit/OkHttp, Kotlinx Serialization, DataStore and WorkManager only where required by the specification.

First inspect the repository and any AGENTS.md instructions. Then provide a short implementation plan for Phase 1. Do not attempt the full application in one change. Phase 1 must establish a buildable project foundation, theme/design system, navigation shell, fake data source, one vertical feature slice and tests. The debug build must work without private credentials or paid services.

Architecture requirements:
- Unidirectional data flow with immutable UiState and typed UiAction.
- Repository interfaces with fake/local/remote implementations where appropriate.
- Room is the source of truth for offline-first screens.
- No generic base ViewModel or unnecessary abstraction.
- User-visible loading, empty, offline and failure states.
- No secrets, employer/client code, internal endpoints or confidential assets.

Before finishing each phase, run formatting/static analysis, unit tests and assembleDebug. Report files changed, tests run, limitations and the next recommended phase. Stop after the requested phase and wait for review.
```

## 11. First Phase Prompts

### 11.1 QueueFlow Phase 1

```text
Implement QueueFlow Phase 1 from the master specification. Create a buildable Compose application with Material 3 theme, Navigation Compose, demo role selection, branch list, branch details and join-queue confirmation using a deterministic fake repository. Implement immutable UiState/UiAction, loading/empty/error previews, repository tests and at least one Compose navigation/UI test. Do not add Firebase or a real backend yet. Finish with assembleDebug and test results.
```

### 11.2 LocalKart Phase 1

```text
Implement LocalKart Phase 1 from the master specification. Create a buildable Compose application with Material 3 theme, demo customer/seller role selection, seeded store list, paginated-style product catalogue backed by a fake repository, product details and a Room-persisted single-store cart. Implement Money without Double, immutable UiState/UiAction, cart business-rule tests and one Compose browse-to-cart test. Do not add real payments, maps or a backend yet. Finish with assembleDebug and test results.
```

### 11.3 FieldLink Phase 1

```text
Implement FieldLink Phase 1 from the master specification. Create a buildable Compose application with Material 3 theme, demo login, Room-backed job list/details, checklist editing and a fake remote source. UI must read from Room as the source of truth. Add a minimal pending-operation outbox when checklist changes are saved offline. Include repository/outbox tests and one Compose job-details test. Do not implement BLE, maps, camera or a real backend in Phase 1. Finish with assembleDebug and test results.
```

## 12. Recommended Milestones

### QueueFlow

1. Foundation, fake branches and join flow.
2. Room cache and active-token state machine.
3. Staff role and token controls.
4. Real-time provider and event versioning.
5. QR check-in and notifications.
6. Offline/error polish, tests, CI and release assets.

### LocalKart

1. Foundation, catalogue and persisted cart.
2. Search, categories, Paging 3 and product details.
3. Checkout validation and address flow.
4. Idempotent order creation and fake payment/COD.
5. Seller inventory and order controls.
6. Real-time tracking, tests, CI and release assets.

### FieldLink

1. Foundation, Room jobs and outbox.
2. Checklist, notes, evidence metadata and completion rules.
3. WorkManager sync, retries and visible sync centre.
4. Equipment simulator application.
5. FieldLink BLE scan/connect/read/notify flow.
6. Service report, tests, CI and release assets.

## 13. Final Portfolio Completion Criteria

The portfolio is ready to share when:

- At least QueueFlow is complete, public and demonstrable.
- A second project has a working MVP or credible beta.
- Every public repository builds from a clean clone.
- Repositories contain meaningful tests and active CI.
- Screenshots and demo videos show real flows rather than static mockups.
- The portfolio site contains case studies, résumé and contact links.
- All claims are truthful and explainable by Mohammad in an interview.
- No confidential employer/client information is present.

## 14. Complete Build Mode — No Phase-by-Phase Approval

Use this mode when the user wants Codex to finish one project end to end without asking for approval after every milestone. Codex must still implement internally in sequential milestones, verify the build after each milestone and repair failures before continuing. “All at once” means one continuous Codex task for one repository; it does not mean placing all three products in one Android repository or implementing them in a single uncontrolled change.

General rules for complete build mode:

- Do not stop after Phase 1 or ask for routine implementation choices already answered by this specification.
- Choose sensible, documented defaults for package name, demo branding and seeded data.
- Use fake/local adapters when credentials, paid services or a deployable backend are unavailable.
- Keep provider interfaces replaceable so a real backend, Firebase, maps or payment provider can be connected later.
- After every milestone, run the relevant tests and `assembleDebug`; fix failures before proceeding.
- Continue through all milestones unless blocked by missing environment capabilities that have no buildable substitute.
- Do not claim a real integration works when only a fake adapter exists. Label demo integrations clearly in the UI and README.
- At completion, run the full verification suite, produce the debug APK, finish the README and provide a gap report.

### 14.1 Complete QueueFlow build prompt

```text
Build the complete QueueFlow MVP described in Android_Portfolio_Codex_Master_Spec.md. Work continuously through every QueueFlow milestone and do not stop for approval after individual phases.

First inspect the repository, installed Android/JDK tooling and any AGENTS.md instructions. If the repository is empty, initialize a production-quality Android project. Use a sensible package name such as com.mohammadsajjad.queueflow unless an existing package is already configured.

Mandatory implementation:
- Kotlin, Jetpack Compose and Material 3 only; no XML layouts.
- Gradle Kotlin DSL and version catalog.
- Single-activity Navigation Compose architecture.
- Hilt, Coroutines/Flow, Room, DataStore and WorkManager where the specification requires them.
- Pragmatic Clean Architecture with immutable UiState, typed UiAction and explicit one-time UiEffect.
- Customer and staff demo roles.
- Branch discovery, branch details, services and waiting estimates.
- Idempotent queue joining and exactly one active token per branch/service.
- Active-token screen with live position, status timeline and estimated wait.
- Staff queue dashboard with call next, recall, skip, start service and complete actions.
- Versioned real-time event interface that ignores stale events.
- A deterministic in-process/demo real-time implementation that works with no credentials. If practical, support two app sessions; otherwise provide a clearly documented demo-control mode.
- QR branch check-in using a replaceable scanner interface. Use CameraX/ML Kit only if available and keep a manual demo-code fallback.
- Notification abstraction with an in-app/demo implementation; FCM must be optional and must not block the build.
- Room caching, offline indicator and last-known active-token state.
- Loading, empty, offline and error states, dark theme, accessibility and localized string resources.
- Unit tests for ETA, token transitions, idempotency and stale-event handling.
- Repository/ViewModel tests and critical Compose UI tests for customer join and staff call-next flows.
- Android Lint/static checks and GitHub Actions for build and unit tests.
- Complete README, architecture/module diagram, demo accounts, setup steps, limitations, screenshots placeholders and demo script.

Implement sequentially but continue automatically:
1. Project foundation, theme, navigation, fake branches and customer join flow.
2. Room cache, active-token state machine and process restoration.
3. Staff role and safe token controls.
4. Versioned real-time updates and reconnect/fallback behavior.
5. QR check-in and notification abstractions.
6. Offline/error polish, localization, accessibility, tests, CI and release documentation.

Use fake/local data by default so a fresh clone builds and the full demo works without Firebase, private APIs or paid services. Do not implement payments, video consultation, multi-tenant billing or a full admin portal.

After each milestone, run relevant unit tests and assembleDebug, repair any failure, then continue. At the end run formatting/static analysis, all available unit and instrumentation tests that the environment supports, and assembleDebug. Report the final architecture, completed flows, verification commands/results, APK path, demo credentials, intentional fake integrations, known limitations and any item that could not be verified. Do not stop early merely to suggest the next phase.
```

### 14.2 Complete LocalKart build prompt

```text
Build the complete LocalKart MVP described in Android_Portfolio_Codex_Master_Spec.md. Work continuously through every LocalKart milestone and do not stop for approval after individual phases.

First inspect the repository, installed Android/JDK tooling and any AGENTS.md instructions. If the repository is empty, initialize a production-quality Android project. Use a sensible package name such as com.mohammadsajjad.localkart unless an existing package is already configured.

Mandatory implementation:
- Kotlin, Jetpack Compose and Material 3 only; no XML layouts.
- Gradle Kotlin DSL and version catalog.
- Single-activity Navigation Compose architecture.
- Hilt, Coroutines/Flow, Room, DataStore, Retrofit/OkHttp abstraction, Paging 3 and WorkManager where required.
- Pragmatic Clean Architecture with immutable UiState, typed UiAction and explicit UiEffect.
- Customer and seller demo roles in the same application.
- Seeded store discovery, storefront, categories, search, filters and paginated product catalogue.
- Product details with images, price and stock state.
- Room-persisted single-store cart with quantity validation and store-switch confirmation.
- Money represented using integer minor units or BigDecimal, never Double.
- Saved-address selection and checkout review.
- Server-authoritative checkout-validation simulation that can demonstrate price and stock changes.
- Idempotent order creation that cannot duplicate an order after repeated taps or retries.
- Cash on delivery and a replaceable fake payment provider. No production payment credentials are required.
- Seller product/inventory list, add/edit product, price/stock update with optimistic version checking, incoming orders and fulfilment controls.
- Customer order history and real-time order status timeline using a replaceable provider with a deterministic local implementation.
- Socket-disconnect fallback behavior or simulated periodic refresh.
- Loading, empty, offline and error states, dark theme, accessibility and localized string resources.
- Unit tests for money, cart rules, checkout reconciliation, idempotency, optimistic locking and order transitions.
- Repository/ViewModel tests and critical Compose UI tests for browse-to-cart-to-checkout and seller fulfilment.
- Android Lint/static checks and GitHub Actions for build and unit tests.
- Complete README, architecture/module diagram, demo accounts, setup steps, limitations, screenshots placeholders and demo script.

Implement sequentially but continue automatically:
1. Project foundation, customer/seller roles, catalogue and persisted cart.
2. Search, filters, categories, Paging 3 and product details.
3. Address flow and checkout price/stock validation.
4. Idempotent order creation, COD and fake payment flow.
5. Seller inventory/product management and order controls.
6. Real-time tracking, offline/error polish, localization, accessibility, tests, CI and release documentation.

Use fake/local data and adapters by default so a fresh clone builds and the complete demo works without private APIs, cloud credentials, paid maps or a real payment account. Do not add a delivery-partner app, live courier GPS, chat, automated returns/refunds, recommendation engine, multi-seller cart or production settlement.

After each milestone, run relevant unit tests and assembleDebug, repair any failure, then continue. At the end run formatting/static analysis, all available unit and instrumentation tests that the environment supports, and assembleDebug. Report the final architecture, completed flows, verification commands/results, APK path, demo credentials, intentional fake integrations, known limitations and any item that could not be verified. Do not stop early merely to suggest the next phase.
```

### 14.3 Complete FieldLink build prompt

```text
Build the complete FieldLink MVP and FieldLink Equipment Simulator described in Android_Portfolio_Codex_Master_Spec.md. Work continuously through every FieldLink milestone and do not stop for approval after individual phases.

First inspect the repository, installed Android/JDK tooling and any AGENTS.md instructions. If the repository is empty, initialize a production-quality Android project. Keep FieldLink and the Equipment Simulator as clearly separated Android application modules or documented sibling projects. Use sensible package names such as com.mohammadsajjad.fieldlink and com.mohammadsajjad.fieldlink.simulator unless existing packages are configured.

Mandatory implementation:
- Kotlin, Jetpack Compose and Material 3 only; no XML layouts.
- Gradle Kotlin DSL and version catalog.
- Single-activity Navigation Compose architecture for each application.
- Hilt, Coroutines/Flow, Room, DataStore, Retrofit/OkHttp abstraction and WorkManager where required.
- Pragmatic Clean Architecture with immutable UiState, typed UiAction and explicit UiEffect.
- Demo technician login, job dashboard, cached job list, filters, details and status timeline.
- Room as the UI source of truth.
- Checklist, notes, evidence metadata, completion review and completion validation.
- Outbox-based offline mutations with stable operation IDs, idempotent upload, ordered processing, retry classification and backoff.
- Visible sync centre with SYNCED, PENDING, SYNCING, FAILED_RETRYABLE and FAILED_REQUIRES_ACTION states.
- Deterministic fake backend that can simulate offline mode, retryable failures, validation failures and successful recovery.
- Equipment Simulator Compose application that advertises the documented BLE service UUID and exposes pairing-code, temperature, voltage, runtime and error-code characteristics with read/notify behavior.
- FieldLink runtime-permission education, BLE scan filtered by service UUID, GATT connection, service validation, demo PIN exchange, characteristic reads, notifications, diagnostic persistence and graceful disconnect.
- Explicit disconnect/forget must suppress automatic reconnection.
- BLE platform operations hidden behind testable interfaces and a fake implementation for environments without Bluetooth hardware.
- Service-report screen generated from job, checklist, evidence metadata and diagnostics.
- Loading, empty, offline, permission-denied and error states, dark theme, accessibility and localized string resources.
- Unit tests for outbox ordering, retry policy, conflicts, completion rules, BLE state reducer, parsing and explicit disconnect/forget behavior.
- Repository/ViewModel tests and critical Compose UI tests for offline job completion and sync recovery.
- Instrumented/manual BLE test plan because JVM tests cannot validate physical GATT behavior.
- Android Lint/static checks and GitHub Actions for build and unit tests.
- Complete README, architecture/module diagram, BLE protocol table, demo setup, limitations, screenshots placeholders and demo script.

Implement sequentially but continue automatically:
1. Project foundation, Room jobs, checklist and outbox.
2. Notes, evidence metadata, completion rules and report model.
3. WorkManager sync, retry handling, conflict rules and sync centre.
4. Equipment Simulator application and documented BLE protocol.
5. FieldLink BLE scan/connect/validate/read/notify/disconnect flow plus hardware-free fake adapter.
6. Report UI, offline/error polish, localization, accessibility, tests, CI and release documentation.

The project must build and demonstrate core flows without a deployed backend or physical BLE peripheral by using fake adapters. Real two-device BLE verification is an additional manual test, not a reason to leave the repository unbuildable. Do not add a full dispatcher application, production BLE cryptography, firmware update, continuous background location, payroll, invoicing, inventory, chat or video calls.

After each milestone, run relevant unit tests and assembleDebug, repair any failure, then continue. At the end run formatting/static analysis, all available unit and instrumentation tests that the environment supports, and assembleDebug for both applications. Report the final architecture, completed flows, verification commands/results, APK paths, demo credentials/PIN, intentional fake integrations, hardware test steps, known limitations and any item that could not be verified. Do not stop early merely to suggest the next phase.
```

### 14.4 Complete portfolio website prompt

```text
Build the complete portfolio website described in Android_Portfolio_Codex_Master_Spec.md for Mohammad Sajjad, Senior Android Engineer. Inspect the existing repository and instructions first. Use the repository's established web stack; if it is empty, choose a lightweight, maintainable static stack that can deploy free to GitHub Pages or an equivalent static host.

Implement Home, Projects, individual project case-study pages, Experience, Services, About and Contact. Add project entries for QueueFlow, LocalKart and FieldLink, but label unfinished projects honestly as In Development. Use placeholder frames for missing screenshots or demo videos rather than inventing results. Include sanitized Android experience, Kotlin/Compose/MVI/MVVM/Clean Architecture/Hilt/Room/Retrofit/Coroutines/Flow/BLE/offline-first skills, Android freelancing services, résumé link placeholder and professional contact placeholders.

Requirements:
- Responsive, accessible, fast and mobile-first.
- Clean engineering-oriented visual design with light/dark support.
- Strong semantic HTML, keyboard navigation, visible focus and good contrast.
- Project cards and case studies must explain problem, users, constraints, architecture, difficult decisions, tests, trade-offs and production roadmap.
- No employer/client names, internal endpoints, branch names, source code, logs, screenshots, customer data or unreleased details unless explicitly supplied and approved.
- No fake testimonials, invented metrics or claims that unfinished features are complete.
- SEO metadata, Open Graph metadata, sitemap/robots where supported, favicon placeholder and a useful 404 page.
- Automated formatting/lint/build checks and deployment documentation.
- README explaining local development, content updates and deployment.

Continue until the complete site builds successfully. Run formatting, lint, tests if configured and production build. Report the final routes, verification results, output directory, placeholder content that Mohammad must replace and deployment steps. Do not stop after creating only a homepage or wireframe.
```

### 14.5 How to use complete build mode

1. Create or open one repository, starting with QueueFlow.
2. Put this master specification in the repository root.
3. Paste the matching complete-build prompt above into Codex.
4. Let Codex work through the milestones continuously.
5. When it finishes, review the APK and README before publishing.
6. Start the next application in a separate repository.

Do not paste all three complete-build prompts into one repository. Finish QueueFlow first, then LocalKart, then FieldLink. This avoids dependency conflicts and gives each project a clean GitHub history.

