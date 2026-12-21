# Mark: tasks

From [work-division.md](../work-division.md), [refactor-and-phase2-tasks.md](../refactor-and-phase2-tasks.md) and [phase2/contracts.md](../phase2/contracts.md). Branch `phase2/mark`; commits look like `Facade: add donateMoney`.

Diagrams (open in draw.io; export SVG/PDF for the SRS):

| File | Shows |
| --- | --- |
| [05-strategy.drawio](../diagrams/05-strategy.drawio) | Figure 7 after the A4 refactor |
| [16-facade.drawio](../diagrams/16-facade.drawio) | Phase 2 Facade: the two facades, their clients and the classes they call |
| [events-module.drawio](../diagrams/events-module.drawio) | Events module (EVT-1..4): model, repository, service, facade, screens |


## Week 1: Phase 1 refactor (Strategy)

- [ ] **A4 one way to send.** In `NotificationService`, delete `setStrategy`, `notify` and the `strategy` field. Keep `notifyByPreference`. Move the "pick the channel, fall back to `IN_APP`" lines into `private NotificationStrategy strategyFor(ChannelType channel)`. Don't rename `notifyByPreference`: Ezz, Ashry and the observers call it.
- [ ] **A4 time zone.** Give `InAppNotification`, `EmailNotification` and `SmsNotification` a `Clock` constructor parameter and use `LocalDateTime.now(clock)`. Pass `clock` in `AppContext` (your own lines only, in a separate commit).
- [ ] **A3 Figure 7.** Done in `05-strategy.drawio`: real client `DonorNotificationObserver`, updated `NotificationService` box, multiplicities at both ends. Re-export `05-strategy.png` (or SVG) from draw.io after the code is merged.
- [ ] **A1 text for Section 7.3.** 3–4 lines: Context = `NotificationService`, Strategy = `NotificationStrategy`, Concrete Strategies = the three channels, Client = the observers. Problem solved: each person gets messages on their own channel, and a new channel is one new class plus one map entry.

## Weeks 2–3: Facade

- [ ] `DonationFacade.donateMoney(caller, amount, details)`: build a `DonationRequest` (`MONEY`, donor, amount), then `donations.submitDonation(caller, request, Set.of())`, then `payments.pay(caller, (MoneyDonation) donation, details)`. If the payment succeeded, call `receipts.receiptFor(donation)` and `new DonationReceiptDocument(receipt).generate()`. Return the payment.
- [ ] Decide with Wael what "a failed payment leaves no paid donation behind" means for the donation row (for example, leave it submitted with an unsuccessful payment row, or reject it). Write the choice in the PR.
- [ ] The task list says `donateMoney` also "notifies", but `DonationFacade` has no `NotificationService`. Either rely on the observers (the receipt is sent by `ReceiptObserver`) or add the parameter. If you add it, tell everyone first, because the constructor is in `AppContext`.
- [ ] `DonationFacade.donateFood(caller, request, addOns)`: passes the call on to `donations.submitDonation`.
- [ ] `EventFacade`: `registerAndSendTicket`, `cancelAndNotify`, `sendReminders`. Subjects: `Your ticket: TKT-3-000034`, `Event cancelled: <title>`, `Event reminder: <title>`. All messages go through `notifyByPreference(user.toRecipient(), ...)`.
- [ ] Payment step on the New donation screen, together with Wael: `PaymentDetails.online(...)` / `PaymentDetails.check(...)`, then `app.getDonationFacade().donateMoney(...)`. Show `payment.getReference()` or the failure.

## Weeks 2–3: Events module (EVT-1..4)

- [ ] `EventRepository`: the 8 methods on `charity_events` and `event_registrations`. Dates as ISO text, `type` by enum name, booleans `0`/`1`.
- [ ] Ticket number: the table needs `ticket_number NOT NULL UNIQUE`, but the 6-digit part is the registration id, which you only get after the insert. Insert with a temporary unique value, then update it to `TKT-<eventId>-<id, 6 digits>` in the same transaction.
- [ ] `EventService` rules:
  - Only a coordinator can call `createEvent`, `updateEvent`, `cancelEvent`, `getRegistrations` and `markAttendance`; anyone else gets `SecurityException`.
  - `createEvent` / `updateEvent` throw `IllegalArgumentException` for an empty title, no start time, or capacity < 0.
  - `register` throws `IllegalStateException` for an event that is cancelled, already started or full (capacity 0 = unlimited), or for a second registration by the same user.
  - `getUpcoming` returns events that aren't cancelled and start after `LocalDateTime.now(clock)`.
- [ ] `EventsController` + `events.fxml` (coordinator): create, edit, cancel; registrations with an Attended tick; a Send reminders button that shows the count.
- [ ] `MyEventsController` + `my-events.fxml` (donor, volunteer): upcoming events, Register, my tickets.
- [ ] Screens call `EventService` only for reads. Every action that sends a message goes through `EventFacade`.

## Week 4: connect and document

- [ ] Run `donateMoney` against Wael's real `PaymentService` and Resha's `DonationReceiptDocument`. Try a card ending in `0000` for the failure path.
- [ ] Demo script (B4): coordinator creates an event, a donor registers and gets a ticket, the coordinator marks attendance and sends reminders, a donor donates money and pays.
- [ ] SRS v2.0 Section 7.4: the Facade diagram + role mapping text; send the Events requirements as implemented for the traceability table.
- [ ] Oral exam page for Facade: intent, roles → our classes, why here (controllers would otherwise call 3–4 services in the right order), the alternative we didn't use (controllers calling the services directly).
- [ ] Teaching session: 15 minutes on Facade (and the Strategy refactor).
