# Phase 2 shared base

This is the common base everyone builds on in parallel. The classes, method signatures, tables and screens below already exist, and the app compiles and runs. Each empty method throws `UnsupportedOperationException("TODO Phase 2 (<owner>)")`. Replace that with your code.

Who does what: [work-division.md](../work-division.md). Full task list: [refactor-and-phase2-tasks.md](../refactor-and-phase2-tasks.md).

## Run it

- `mvn javafx:run`. On first start, a Phase 1 database gets the new tables, the `active` and `password_hash` columns, and the two new accounts automatically.
- Accounts: `coordinator@fooddonation.org`, `admin@fooddonation.org`, `volunteer@fooddonation.org`, or register a donor.
- New pages show a placeholder saying "Coming in Phase 2" until their owner builds them.

## Rules

1. **Only change your own files** (table below). If you need something in a file you don't own, ask its owner.
2. **Don't change a signature in this base without telling the people who use it.** That includes interfaces, public methods, constructors and table columns. The interfaces several people depend on are `DonationOperations`, `UserAdministration`, `DonationState`, `Command`, `PaymentGateway` and `DocumentGenerator`.
3. **Shared files** (`AppContext`, `ControllerFactory`, `schema.sql`, `seed*.sql`, the four `*-panel.fxml` files and their controllers, `DatabaseConnection`, `UserRepository`, `User`, `Role`): keep your change small and in its own commit, then pull before you push.
4. **One branch per person** (`phase2/<name>`), with a pull request into `main`. Pull `main` into your branch at least every two days.

## Decisions (carry on from [Phase 1](../phase1/contracts.md))

- **Roles:** `Role` is now `DONOR, COORDINATOR, VOLUNTEER, ADMIN`. `UserRepository` creates the matching class (`Donor`, `Coordinator`, `Volunteer`, `Admin`). Login opens the panel for the role.
- **Volunteers are users.** Name, email and channel are in `users`. Skills and availability are in `volunteer_profiles` and are loaded by `VolunteerRepository`. The volunteer list in `app.properties` stays until Ezz moves `VolunteerNotificationObserver` to the database volunteers.
- **Deactivating** (`User.active`, column `users.active`): deactivated users can't sign in. Users are never deleted.
- **Passwords:** the `users.password_hash` column exists. Jana decides the hashing and changes `AuthService.login`.
- **Caller first:** like Phase 1, every service method takes `User caller` as its first parameter. Role checks move into the proxies (Jana). Until then, the services keep their own checks.
- **Screens use the proxies and facades, not the real classes behind them.** That means `app.getDonationOperations()` (the proxy), `app.getUserAdmin()` (the proxy), `app.getDonationFacade()` and `app.getEventFacade()`. The proxies only pass calls on for now, so they're safe to use today. The Phase 1 screens still take `DonationService` until Jana switches them over.
- **State:** `DonationService` keeps saving the status by name (`donations.status_id`). A `DonationState` only decides which move is allowed and what comes next. The rejection reason stays in the service. The same applies to assignments (`assignments.status` is an `AssignmentStatus` name).
- **Command:** coordinator actions and lookup changes run through `CommandInvoker.run(caller, command)`, which writes one row in `command_log`. Only lookup commands can be undone. Donation commands can't, because their messages have already been sent.
- **Adapter:** `FakeBankApi` and `CheckClearingService` (package `payment.external`) act as outside libraries. **Don't change them.** Adapt them. A card number ending in `0000` is always declined, so the failure path can be demonstrated.
- **Template Method:** `DocumentGenerator.generate()` is `final`. Documents are plain text, shown with `Controls.showDocument` and sent through `NotificationService`.
- **Facade:** a facade only coordinates the classes behind it and contains no business rules of its own. Messages for events go through `EventFacade`; `EventService` doesn't send messages itself.
- **Storage formats** (same as Phase 1): dates and times are ISO text, enums are stored by name, booleans are `0`/`1`, money is decimal text. Each new table has a comment in `schema.sql`.
- **New columns on old tables:** add them to `schema.sql` **and** to `DatabaseConnection.addMissingColumns()`, so older databases get them too.

## Who owns which files

| Owner | Pattern files | Module files | Screens |
| --- | --- | --- | --- |
| **Ezz** | `command/*` (`Command`, `CommandInvoker`, `CommandRecord`, the 7 commands) | `model/volunteer/{Assignment, VolunteerHours, TaskType, AssignmentStatus}`, `model/user/{Volunteer, Skill}`, `VolunteerRepository`, `CommandLogRepository`, `VolunteerService` | `VolunteerPanelController`, `MyTasksController`, `VolunteerHoursController`, `VolunteerAssignmentsController` + their FXML |
| **Resha** | `document/*` (`DocumentGenerator` + 4 documents) | `model/beneficiary/*`, `BeneficiaryRepository`, `BeneficiaryService` | `BeneficiariesController` + FXML |
| **Wael** | `payment/*` (`PaymentGateway`, the 2 adapters; `external/*` is fixed) | `model/payment/*`, `PaymentRepository`, `PaymentService`, `schema.sql`, `seed*.sql`, `DatabaseConnection`, ER diagram | `PaymentsController` + FXML; the payment step in `SubmitDonationController` (with Mark) |
| **Mark** | `facade/*` (`DonationFacade`, `EventFacade`) | `model/event/*`, `EventRepository`, `EventService` | `EventsController`, `MyEventsController` + FXML |
| **Ashry** | `model/donation/state/*`, `model/volunteer/state/*` | `DonationService`, `service/donationevent/*` | `ReviewDonationsController` (buttons from the state, runs Ezz's commands) |
| **Jana** | `proxy/*` (`DonationServiceProxy`, `AdminServiceProxy`) | `service/{DonationOperations, UserAdministration, UserAdminService}`, `AuthService`, `UserRepository`, `model/user/{User, Role, Admin}` | `AdminPanelController`, `UserManagementController`, `AuditLogController`, `LoginController`, `ProfileController` + FXML |

`AppContext` and `ControllerFactory` belong to everyone: add your own lines only (rule 3).

## Week 1 checklist

- [ ] Everyone has read this file and the classes they own, and agrees with the signatures (or has raised a change).
- [ ] Everyone's Phase 1 refactor (A3, A4) is merged.
- [ ] Jana's diagram legend is in `docs/diagrams/`, and everyone uses it for their Phase 2 diagram.
