# Work division (sample): Phase 1 refactor + Phase 2

Task IDs (A1, B1, …) refer to [refactor-and-phase2-tasks.md](refactor-and-phase2-tasks.md).

Each person keeps the area they built in Phase 1, so they fix their own diagram and code. Each person also gets **one Phase 2 pattern plus one module part**, so the work is about the same size for everyone. Each person draws the diagrams and writes the SRS text for their own patterns.

## Who does what

| Person | Phase 1 refactor | Phase 2 patterns | Phase 2 module |
| --- | --- | --- | --- |
| **Ezz** | Factory: replace the `switch` with a creator registry; fix Figure 3 (A3, A4) | **Command** (coordinator actions with history, undo for lookup CRUD) | **Volunteers** (VOL-1..4): profiles, skills, availability, assign to pickups and deliveries, log hours |
| **Resha** | Decorator: fix Figure 4 (`FoodDonation` level, money note, passing calls on to `wrapped`) (A3) | **Template Method** (`DocumentGenerator`: receipt, tax summary, volunteer certificate, impact report) | **Beneficiaries** (BEN-1..4): CRUD, distributions, history, impact report |
| **Wael** | Singleton: remove the test-only constructor; fix Figure 5; update the ER diagram (A3, A4) | **Adapter** (`PaymentGateway`, `OnlinePaymentAdapter`, `CheckPaymentAdapter`) **Payment** (PAY-1); owns the schema and `DatabaseConnection` (the new tables are in the base; check them, and keep older databases upgrading) |
| **Mark** | Strategy: keep only one way to send in `NotificationService`; time zone in the email and SMS logs; fix Figure 7 (A3, A4) | **Facade** (`DonationFacade.donateMoney`, `EventFacade`) | **Events** (EVT-1..4): create and manage events, registration and tickets, attendance, reminders |
| **Ashry** | Observer: add `DONATION_APPROVED`, rename `DonationEventType` and `CoordinatorNotificationObserver`; fix Figure 6 (A3, A4) | **State** (donation lifecycle, and the volunteer assignment status) | Coordinator screen: buttons enabled from the current state, action history (uses Ezz's commands) |
| **Jana** | Whole-system diagram (Figure 9: legend, missing classes, split or A3), MVC (Figure 8), `.gitattributes`, SRS text fixes (A1, A2, A5) | **Proxy** (`DonationServiceProxy`, `AdminServiceProxy`; role checks move out of the services) | **Admin pages** (ADM-1): users, roles, deactivate, passwords, audit log page |

## Schedule

| Week | What | Done when |
| --- | --- | --- |
| **1** | The shared base is ready: new tables, interfaces, empty classes and placeholder screens ([phase2/contracts.md](phase2/contracts.md)). Everyone: read the classes you own and agree the signatures; do your Phase 1 refactor. | Signatures agreed, refactor merged |
| **2–3** | Individual work: pattern + module + screens. Each person opens a pull request for their work. | Each feature works on its own in the GUI |
| **4** | Connect everything: Mark's facades call Wael's payment and Resha's receipts; Jana's proxies wrap Ashry's services. Run the full demo script (B4) together. Jana combines the SRS v2.0 from everyone's sections. | Full demo works on a fresh database and on an old Phase 1 database |
| **Before the oral exam** | Teaching session: each person spends about 15 minutes explaining their pattern to the other five (intent, roles → our classes, why here). | Everyone can explain all 6 patterns |

## Dependencies to watch

- **The tables are already in `schema.sql`.** If you need a column changed, ask Wael, so every module sees the same schema.
- **Ashry's State** changes `DonationService`. Jana's Proxy wraps the same service, so agree the `DonationOperations` interface first.
- **Mark's `DonationFacade`** needs Wael's `PaymentGateway` and Resha's receipt generator. Mark can use the interfaces with stubs until those are ready.
- **Ezz's commands** call Ashry's state-based `DonationService` (approve, reject, pick up, deliver). Agree the method names in week 1.
- **Ezz's volunteer assignments** notify through Mark's `NotificationService` and use Ashry's State for the assignment status.
- Everyone sends their diagram as a draw.io file to `docs/diagrams/` using the shared legend Jana sets up in week 1.
