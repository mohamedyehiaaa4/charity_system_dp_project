# Kheir: Phase 1 refactor and Phase 2 tasks

Reviewed on 14 December 2026 against the code on `main` (commit a0cc86f), `docs/diagrams/*`, the SRS v1.1 and the course brief (Major Task SP 2026).

Each task says where the problem is. Tasks marked **[D]** are diagram tasks, **[C]** code and **[S]** the SRS.

---

## Part A: Phase 1 refactor

### A1. Problems in every diagram

- [ ] **[D] Make the diagrams readable in the PDF.** Figure 9 (whole system) is a 2795×1666 PNG shrunk onto a rotated page, so the text can't be read when printed. Figures 4 to 7 have the same problem at a smaller scale. Export every diagram from draw.io as **SVG or PDF** (vector) and include it at full text width. Give the whole-system diagram its own A3 page, or split it (see A2).
- [ ] **[D] Add a legend to the whole-system diagram.** The 18 grey dashed boxes are the planned Phase 2 classes, but neither the diagram nor its caption says so. Add a key: white solid box = implemented, grey dashed box = Phase 2. Also add a key for arrow types: generalization, realization, association, aggregation, composition and dependency.
- [ ] **[D] Check every relationship's notation.** Use one meaning per line style everywhere:
  - `extends`: solid line with a hollow triangle.
  - `implements`: dashed line with a hollow triangle. Use this for `DonationService`→`DonationSubject`, each observer→`DonationObserver` and each channel→`NotificationStrategy`.
  - A field of another class's type: solid line with an open arrow, and multiplicity **at both ends**. Several ends are missing one, for example `Donation`–`DonationStatus` and `FoodDonation`–`FoodCategory`/`StorageType` (`*` is missing on the Donation side).
  - Only uses the other class: dashed line with an open arrow.
- [ ] **[D] Merge sibling generalization arrows into one shared triangle.** For example, the four food donations→`FoodDonation` and the four wrappers→`DonationDecorator` each have their own triangle side by side.
- [ ] **[D] Stop lines from passing through package frames and labels.** In the whole-system diagram, the `Assignment`→`Donation` and `EventRegistration`→`User` lines cross unrelated packages, and the `donor` label sits on the Donation frame. In Figure 8 (MVC), the arrow runs through the word "Controller".
- [ ] **[S] Write a short explanation under each pattern figure (Section 7.3).** Right now Section 7.3 only has the pictures. For each pattern, add 3–4 lines that map each GoF role to our class, for example "Creator = `DonationCreator`, ConcreteCreator = `CookedFoodCreator` …, Product = `Donation`". Also say what problem the pattern solves here. The examiner grades representation, and these lines are where it gets explained.

### A2. Whole-system class diagram (Figure 9)

- [ ] **[D] Add the classes that are missing.** The diagram doesn't show:
  - the MVC layer (a `controller` package with `Navigator`, `Session` and the screen controllers, and a `view` package)
    - `AppContext`, `AppConfig` and `ControllerFactory`# we dont want these classes
  - the four concrete observers
  - the three concrete notification channels and `InAppInbox`
  - `DonationEvent` and `EventType`
  - `DonationSubject`
  - `AuthService`→`UserRepository`, `LookupService` and `DonationService`→`LookupRepository`/`UserRepository`

  You can collapse a package to its name with a note such as "see Figure 6".
- [ ] **[D] Show the attributes `Donation` holds.** The `Donation` box lists only `id`, `createdAt`, `expiry` and `rejectionReason`. It is missing `type : DonationType`, and `donor`/`status` only appear as association lines, so label those lines with the role names.
- [ ] **[D] Choose how to split it.** Either one A3 diagram, or one overview of packages and their dependencies plus one diagram per module. Splitting it is easier to read and easier to keep in sync with the code in Phase 2.

### A3. Pattern diagrams that don't match the code

- [ ] **[D] Decorator (Figure 4).** The diagram has the four food donations extending `Donation` directly. In the code they extend `FoodDonation`, so add `FoodDonation` as an abstract component between them. `MoneyDonation` is drawn as a decoratable component, but `DonationFactory.applyAddOns` refuses add-ons for money. Add a note `{add-ons: food donations only}`. Also add a note saying `DonationDecorator` passes every getter and setter on to `wrapped`.
- [ ] **[D] Factory (Figure 3).** Show the `switch` in `DonationFactory.buildDonation`. Write it as a note, or as `- creatorFor(type) : DonationCreator`. Replace the made-up stereotype «Client entry point» with «Client». Mark `DonationCreator.buildDonation` as `{final}`, and add a note that it calls `createDonation`. That is a Template Method, which we can point to in Phase 2.
- [ ] **[D] Strategy (Figure 7).** Remove the pseudo-class "Observers (Client)" and put a real client there, `DonorNotificationObserver`. Update the `NotificationService` box after A4 changes it.
- [ ] **[D] Singleton (Figure 5).** The code has a second, package-private constructor, `DatabaseConnection(String dbPath)`, which the diagram doesn't show. Either show it with a note `«test only»` or remove it (A4).
- [ ] **[D] Observer (Figure 6).** Update class and enum names after the A4 renames. Add the realization arrow from `DonationService` to `DonationSubject`, so it is clearly realization and not dependency.
- [ ] **[D] MVC (Figure 8).** Fix the overlapping label. Add `Navigator`/`Session` and the `AppContext` link that shows where the controller gets its services.

### A4. Code changes that make the patterns cleaner to show and defend

- [ ] **[C] Strategy: `NotificationService` has two separate ways to send.** The first is `setStrategy` + `notify`, which only the tests use. The second is the `strategies` map + `notifyByPreference`, which the app uses. In the oral exam this looks like two half-patterns. Keep one: `notifyByPreference` picks the strategy from the map and delegates to it. Delete `setStrategy` and `notify`, or make `notify` the private step that does the delegating. Update the tests.
- [ ] **[C] Factory: remove the `switch` so a new food type needs no edit to existing code (NFR-1).** Replace it with a `Map<DonationType, DonationCreator>` registry (`register(type, creator)`), filled in `AppContext`. Update the tests and Figure 3.
- [ ] **[C] Observer: rename to avoid clashing with Phase 2.** Rename `service.donationevent.EventType` to `DonationEventType` (Phase 2 adds charity *events*). Rename `CoordinatorDashboardObserver` to `CoordinatorNotificationObserver`, because it sends messages and doesn't update a dashboard.
- [ ] **[C] or [S] Observer: approval event.** SRS Table 2 and Section 7.2 list a "Donation approved" event, but the code has no `DONATION_APPROVED`. `ReceiptObserver` looks for `STATUS_CHANGED` with status Approved instead. Either add `DONATION_APPROVED`, which is cleaner for `ReceiptObserver` and works well with the State pattern in B1, or reword the SRS.
- [ ] **[C] Singleton: the package-private `DatabaseConnection(String)` constructor makes a second instance possible.** Replace it with a static `useDatabase(path)` that must be called before the first `getInstance()`, and use that in `TestDatabase`.
- [ ] **[C] The email, SMS and in-app logs use the computer's time zone (`LocalDateTime.now()`).** Use the `Clock` from `AppConfig` instead, as `DonationService` already does. This is still open from the old todo.
- [ ] **[C] Add `.gitattributes` for consistent line endings.** Still open from the old todo.

### A5. SRS text corrections

- [ ] **[S] Reference 1 (Section 1.4) says "Major Task SP 2025".** The current brief is SP 2026. Also replace `docs/requirements/Major Task SP 2025.docx` in the repo.
- [ ] **[S] Bring Sections 7.2 and 7.3 in line with the A3 and A4 changes** (names, the approved event, the Strategy context).
- [ ] **[S] Add the brief's requirements that are missing from Section 3.** These become Phase 2 work:
  - **VOL-3**: track volunteer hours and generate certificates.
  - **VOL-4**: match volunteers to tasks by preferences and qualifications.
  - **EVT-4**: event ticketing.
  - **BEN-4**: monitor and report on program impact.
  - **PAY-1**: add "in-kind" as a donation method; it is already covered by food donations, so say so.
  - Social media stays out of scope, and Section 2.6 already says so.
- [ ] **[S] Bump the SRS to v1.2 and add a revision-history row.**

---

## Part B: Phase 2 (10 marks for code + 10 per student in the oral exam)

Every student is asked about **every** pattern in the oral exam, including Iterator, even though Iterator is crossed out of the code table. Each pattern can have one owner, but everyone must be able to explain all of them.

### B1. Patterns, placed where they fit this codebase

| Pattern | Where | Tasks |
| --- | --- | --- |
| **State** | Donation lifecycle. `DonationService.changeStatus` currently compares `from`/`to` strings. | [ ] `DonationState` interface with `approve`, `reject`, `pickUp`, `deliver`. [ ] `SubmittedState`, `ApprovedState`, `RejectedState`, `PickedUpState`, `DeliveredState`; the final states throw on every action. [ ] `Donation` holds its state, restored from `status_id`. [ ] `DonationService` delegates. [ ] The coordinator screen enables buttons from `state.allowedActions()`. [ ] Optional second use: volunteer `Assignment` (Assigned → In progress → Complete). [ ] State diagram + class diagram. |
| **Command** | Coordinator actions and lookup CRUD. | [ ] `Command` interface with `execute()` and `undo()`. [ ] `AddLookupCommand`, `RenameLookupCommand` and `DeleteLookupCommand`, with an **Undo** button on the Lookup tables screen. [ ] `ApproveCommand`, `RejectCommand`, `MarkPickedUpCommand` and `MarkDeliveredCommand`, run through a `CommandInvoker` that keeps a history/audit log, shown on an admin page. [ ] Diagram. |
| **Adapter** | Payment (PAY-1). | [ ] `PaymentGateway` target interface (`pay(donation, details) : PaymentResult`). [ ] A simulated third-party `FakeBankApi` with a different API, for example `chargeCents(String token, long cents)`, plus `OnlinePaymentAdapter`. [ ] `CheckPaymentAdapter` around a `CheckClearingService`. [ ] Optional: an `SmsProviderAdapter` so `SmsNotification` calls a "vendor" API. [ ] Diagram. |
| **Facade** | A single entry point for each module, used by the controllers. | [ ] `DonationFacade.donateMoney(caller, amount, method)`: creates the donation, then pays, then generates the receipt, then notifies. [ ] `EventFacade` / `VolunteerFacade` for the controllers. [ ] Controllers use the facades rather than several services from `AppContext`. [ ] Diagram. |
| **Template Method** | Generated documents (receipts, tax summary, certificates, reports). | [ ] Abstract `DocumentGenerator` with a `final generate()` that calls `header()`, `body()`, `totals()` and `footer()`. [ ] `DonationReceiptGenerator`, `AnnualTaxSummaryGenerator`, `VolunteerCertificateGenerator` (VOL-3) and `ImpactReportGenerator` (BEN-4). [ ] Mention `DonationCreator.buildDonation` as a second example. [ ] Diagram. |
| **Proxy** | Role checks. Today `requireCoordinator` is written into the services. | [ ] Pull out interfaces (`DonationOperations`, `UserAdministration`). [ ] `DonationServiceProxy` and `AdminServiceProxy` check the signed-in user's role and then call the real service. [ ] Remove the role checks from the real services. [ ] Optional: a caching proxy for `LookupRepository`. [ ] Diagram. |
| **Iterator** | Coordinator lists (oral exam only). | [ ] `DonationCollection` with `priorityIterator()` and `statusIterator(status)`, implementing `Iterable`. Use it for the dashboard list and for event attendee lists. [ ] Diagram. |  # The iterator doesnt need to be applied

### B2. Core modules (Core module management)

- [ ] **Database:** tables for `beneficiaries`, `distributions`, `volunteers` (or volunteer fields on `users`), `assignments`, `volunteer_hours`, `events`, `event_registrations`, `payments`, plus an `active` column on `users` and a password hash. Update `schema.sql`, `seed.sql`, the migration in `DatabaseConnection` and the ER diagram (SRS Section 6).
- [ ] **Beneficiaries (BEN-1..4):** model, repository and service; CRUD screen; record a distribution against a donation; history; impact report.
- [ ] **Volunteers (VOL-1..4):** volunteer accounts (role `VOLUNTEER`) with skills and availability. Assign them to pickup and delivery tasks, matched by skill. They see their own tasks, log hours and get a certificate. This replaces the volunteer contact list in `app.properties`.
- [ ] **Events (EVT-1..4):** create, edit and cancel events; registration, tickets and attendance; reminders through `NotificationService` (finishes COM-3).
- [ ] **Payment (PAY-1):** online (simulated) or check payment for money donations, linked to the donation and its receipt. The coordinator's money total uses only successful payments.
- [ ] **Sign-in:** add passwords, which the SRS promises for Phase 2.

### B3. Admin pages (ADM-1)

- [ ] `Admin` role and seeded admin account.
- [ ] Admin panel: list users, create, edit, deactivate/reactivate, change role.
- [ ] Command history/audit log page (from B1).
- [ ] Deactivated users can't sign in, and admin actions go through `AdminServiceProxy`.

### B4. Whole system working

- [ ] `mvn clean verify` passes, with tests for each new pattern and module.
- [ ] End-to-end demo script covering every role: donor donates food and money and pays; coordinator approves (State + Command), assigns a volunteer, records a distribution and creates an event; volunteer logs hours and gets a certificate; admin deactivates a user.
- [ ] Startup on a fresh database and on an existing Phase 1 database (migration).

### B5. Phase 2 documentation

- [ ] SRS v2.0: mark Phase 2 requirements as implemented in the traceability table; add Section 7.4 "Design Patterns (Phase 2)" with one diagram and the role-mapping text per pattern; update the ER diagram and the whole-system diagram (no grey boxes should be left).
- [ ] Oral exam preparation: one page per pattern covering intent, roles → our classes, why we chose it here, and the alternative we didn't use.
