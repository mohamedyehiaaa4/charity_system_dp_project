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

## Working in parallel without waiting

Every class and method someone else depends on **already exists in the base with its final name**. Write your code against those names now, even if the method still throws `TODO Phase 2`. When the owner finishes, your code works without any change.

**Rules**

1. **Never rename** a class, method, parameter order or table column listed below. If one has to change, tell the people in its row first.
2. **Need something new from someone?** Agree the name in the group chat, then the **owner** adds it as an empty method that throws `TODO Phase 2 (<owner>)` and pushes it the same day. You can call it right away.
3. **To try your part before the owner is done**, use a small fake in **your own** code. For example, an anonymous class that implements `PaymentGateway` and always succeeds. Delete it before your pull request; never edit the owner's file to do this.

### Naming conventions for new code

| What | Convention | Example |
| --- | --- | --- |
| Branch | `phase2/<name>` | `phase2/ezz` |
| Commit message | `<Pattern or module>: <what changed>` | `State: add ApprovedState moves` |
| Pattern classes | Name ends with the pattern role | `SubmittedState`, `ApproveDonationCommand`, `OnlinePaymentAdapter`, `DonationFacade`, `DonationServiceProxy`, `VolunteerCertificateDocument` |
| Model / service / repository / screen | `<Thing>`, `<Thing>Service`, `<Thing>Repository`, `<Thing>Controller` + `<thing>.fxml` (kebab-case) | `Beneficiary`, `BeneficiaryService`, `BeneficiaryRepository`, `BeneficiariesController` + `beneficiaries.fxml` |
| Repository methods | `save`, `update`, `delete`, `findById`, `findAll`, `findBy<Field>` | `findAssignmentsByVolunteer(volunteerId)` |
| Service methods | A verb; `User caller` is always the first parameter; reads start with `get` | `assign(caller, volunteerId, donationId, task)`, `getMyRegistrations(caller)` |
| Errors | Bad input: `IllegalArgumentException`. Move not allowed now: `IllegalStateException`. Wrong role: `SecurityException` | |
| Status names | Use the constants, never typed text | `DonationStatus.DELIVERED`, `AssignmentStatus.COMPLETE` |
| Numbers on documents | `<PREFIX>-<year or parent id>-<id, 6 digits>` | Receipt `R-2026-000012` (exists), ticket `TKT-<eventId>-000034`, certificate `CERT-2026-000007`, payment reference = the gateway's reference |
| Message subjects | `<Topic>: <detail>` | `New task: Pickup for donation #12`, `Event reminder: Food drive`, `Your ticket: TKT-3-000034` |

### Who calls whom (exact names)

| Caller | Calls (owner) | Exact names to use |
| --- | --- | --- |
| **Ezz**: donation commands | Ashry / Jana | `DonationOperations.approve(caller, id)`, `reject(caller, id, reason)`, `markPickedUp(caller, id)`, `markDelivered(caller, id)`. Take it from `app.getDonationOperations()`. |
| **Ezz**: lookup commands | Phase 1 (Jana) | `LookupService.create(caller, type, name)`, `rename(caller, type, id, newName)`, `delete(caller, type, id)`, `getAll(type)` |
| **Ezz**: assignment status | Ashry | `AssignmentStates.forStatus(status)`, then `.start()` / `.complete()`, then `.status()` to save |
| **Ezz**: telling a volunteer | Mark | `notifications.notifyByPreference(volunteer.toRecipient(), subject, message)`. This method stays after Mark's Strategy refactor; `setStrategy`/`notify` are the ones that go. |
| **Ezz**: certificate | Resha | `new VolunteerCertificateDocument(volunteer, totalHours, LocalDate.now(clock)).generate()` |
| **Ashry**: coordinator buttons | Ashry (own) | `DonationStates.forStatus(donation.getStatus().getName()).allowedActions()` returns a `Set<DonationAction>` (`APPROVE`, `REJECT`, `PICK_UP`, `DELIVER`) |
| **Ashry**: running the actions | Ezz | `commands.run(caller, new ApproveDonationCommand(donationOperations, caller, id))`; the same pattern works for `RejectDonationCommand(..., id, reason)`, `MarkPickedUpCommand` and `MarkDeliveredCommand`. Take it from `app.getCommands()`. |
| **Ashry**: money total on the dashboard | Wael | `PaymentService.totalReceived()`. Add `app.getPayments()` to `ReviewDonationsController`'s constructor. |
| **Ashry**: volunteers to notify (observer) | Ezz | `VolunteerRepository.findAllVolunteers()` replaces the `app.properties` list in `VolunteerNotificationObserver` |
| **Mark**: `DonationFacade.donateMoney` | Ashry / Jana, Wael, Resha | Build a `DonationRequest` with `setType(DonationType.MONEY)`, `setDonor(donor)`, `setAmount(amount)`. Then `donations.submitDonation(caller, request, Set.of())`, `payments.pay(caller, (MoneyDonation) donation, details)`, `receipts.receiptFor(donation)` and `new DonationReceiptDocument(receipt).generate()` |
| **Mark / Wael**: payment step on the New donation screen | Wael, Mark | `PaymentDetails.online(cardNumber, cardHolder)` or `PaymentDetails.check(checkNumber, bankName)`, then `app.getDonationFacade().donateMoney(caller, amount, details)` returns a `Payment` (`isSuccessful()`, `getReference()`) |
| **Resha**: distributing delivered food | Ashry / Jana | `DonationOperations.getAllDonations(caller)`, keeping only `DonationStatus.DELIVERED.equals(d.getStatus().getName())` |
| **Resha**: receipts and tax summary | Phase 1 (Ashry) | `ReceiptService.getReceipt(caller, donationId)` and `getAnnualSummary(caller, donorId, year)`, passed to `DonationReceiptDocument` / `AnnualTaxSummaryDocument` |
| **Jana**: audit log page | Ezz | `CommandInvoker.history()` returns a `List<CommandRecord>` (`getUserName()`, `getDescription()`, `getExecutedAt()`), newest first |
| **Jana**: protecting donations | Ashry | `DonationServiceProxy` wraps `DonationOperations`. Ashry keeps the 7 method signatures in `DonationOperations` unchanged. |
| **Jana**: switching the Phase 1 screens to the proxy | Ashry, Ezz | Change the constructor parameter from `DonationService` to `DonationOperations` and pass `app.getDonationOperations()` in `ControllerFactory` |
| **Everyone**: signed-in user | Phase 1 | `session.getUser()`; check the role with `getRole() == Role.X`; for a volunteer, `(Volunteer) session.getUser()` |

### Other things to watch

- **The tables are already in `schema.sql`.** If you need a column changed, ask Wael, so every module sees the same schema.
- **Two people change `ReviewDonationsController`**: Ashry (state buttons, commands) and Jana (switching to the proxy). Ashry goes first; Jana makes her one-line constructor change after that.
- **Everyone sends their diagram** as a draw.io file to `docs/diagrams/`, using the shared legend Jana sets up in week 1.
