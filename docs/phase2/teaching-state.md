# Teaching notes: State (Ashry, about 15 minutes)

Figure: `docs/diagrams/13-state.pdf`. Code: `model/donation/state/*`, `model/volunteer/state/*`, `DonationService.changeStatus`, `ReviewDonationsController.updateButtons`.

## 1. Intent (2 min)

GoF: *allow an object to alter its behavior when its internal state changes; the object will appear to change its class.*

In plain words: when what an object may do depends on its status, put the rules for each status in its own class instead of `if`/`switch` on the status everywhere.

## 2. The problem in our code (2 min)

Phase 1 `DonationService.changeStatus(caller, id, from, to, reason)` compared strings:

```java
if (!from.equals(current)) throw new IllegalStateException(...);
```

and `ReviewDonationsController.updateButtons` repeated the same rules to enable buttons
(`approveButton.setDisable(!SUBMITTED.equals(status))` ...). Two places knew the lifecycle; adding a status meant editing both.

## 3. Roles mapped to our classes (4 min, show the figure)

| GoF role | Donations | Assignments |
| --- | --- | --- |
| State | `DonationState` | `AssignmentState` |
| ConcreteState | `SubmittedState`, `ApprovedState`, `PickedUpState`, `RejectedState`, `DeliveredState` | `AssignedState`, `InProgressState`, `CompleteState` |
| Context | `DonationService` | `VolunteerService` |
| Client | `ReviewDonationsController` (buttons) | Ezz's volunteer screens |

- Every move (`approve`, `reject`, `pickUp`, `deliver`) is a **default method that throws** `IllegalStateException`. A state overrides only the moves it allows and **returns the next state**.
- `RejectedState` and `DeliveredState` override nothing, so they are final.
- `allowedActions()` returns a `Set<DonationAction>`; the screen enables exactly those buttons.

## 4. Walk through one move (3 min)

Coordinator clicks **Approve** on donation #12:

1. `ReviewDonationsController` runs `ApproveDonationCommand` through `CommandInvoker` (Command, Ezz).
2. The command calls `DonationServiceProxy.approve` (Proxy, Jana), which checks the role and calls `DonationService.approve`.
3. `changeStatus` does `DonationStates.forStatus("Submitted")` → `SubmittedState`, then `.approve()` → `ApprovedState`.
4. The service saves `"Approved"`, then fires `DONATION_APPROVED` (Observer): the donor is told and gets the receipt.

If the donation were Delivered, step 3 throws "Can't approve a donation that is Delivered" and nothing is saved or sent.

## 5. Why this design (2 min)

- **No state field in `Donation`.** The status is already stored by name (`donations.status_id`), so the service looks the state up on each move. Nothing new to keep in sync with the database. Trade-off: the GoF Context usually *holds* its state; ours re-creates it from the stored status. Same behavior, simpler persistence.
- **The state decides, the service acts.** States only say what is allowed and what comes next. Saving, the rejection reason and notifications stay in the service, so the states have no database or messaging code.
- **Default methods** keep each state to the moves it allows: no copy-pasted `throw` in five classes.

## 6. Likely exam questions (2 min)

- *State vs Strategy?* Same structure (context delegates to an interface). Strategy: the **client** picks an algorithm and it usually doesn't change itself (our notification channels). State: the **states** decide the next state themselves, and the behavior follows the object's lifecycle.
- *How do you add a status, e.g. "Cancelled"?* Add `CancelledState`, have `SubmittedState` return it from a new `cancel()` move, add it to `DonationStates.forStatus` and `DonationAction`. The service and the screen don't change.
- *Where are invalid moves stopped?* In the state, before anything is saved, with `IllegalStateException` (our convention for "move not allowed now").
- *Who creates the states?* `DonationStates.forStatus(name)` / `AssignmentStates.forStatus(status)`, from the stored status.
