package com.fooddonation.app;

import com.fooddonation.command.CommandInvoker;
import com.fooddonation.facade.DonationFacade;
import com.fooddonation.facade.EventFacade;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.payment.CheckPaymentAdapter;
import com.fooddonation.payment.OnlinePaymentAdapter;
import com.fooddonation.payment.external.CheckClearingService;
import com.fooddonation.payment.external.FakeBankApi;
import com.fooddonation.persistence.BeneficiaryRepository;
import com.fooddonation.persistence.CommandLogRepository;
import com.fooddonation.persistence.EventRepository;
import com.fooddonation.persistence.PaymentRepository;
import com.fooddonation.persistence.VolunteerRepository;
import com.fooddonation.proxy.AdminServiceProxy;
import com.fooddonation.proxy.DonationServiceProxy;
import com.fooddonation.service.BeneficiaryService;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.EventService;
import com.fooddonation.service.PaymentService;
import com.fooddonation.service.UserAdminService;
import com.fooddonation.service.UserAdministration;
import com.fooddonation.service.VolunteerService;
import com.fooddonation.service.donationevent.CoordinatorNotificationObserver;
import com.fooddonation.service.donationevent.DonorNotificationObserver;
import com.fooddonation.service.donationevent.ReceiptObserver;
import com.fooddonation.service.donationevent.VolunteerNotificationObserver;
import com.fooddonation.model.donation.CookedFoodCreator;
import com.fooddonation.model.donation.DonationFactory;
import com.fooddonation.model.donation.DonationType;
import com.fooddonation.model.donation.FreshProduceCreator;
import com.fooddonation.model.donation.MoneyDonationCreator;
import com.fooddonation.model.donation.PackagedFoodCreator;
import com.fooddonation.model.donation.RefrigeratedFoodCreator;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.notification.EmailNotification;
import com.fooddonation.notification.InAppInbox;
import com.fooddonation.notification.InAppNotification;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.notification.SmsNotification;
import com.fooddonation.persistence.DatabaseConnection;
import com.fooddonation.persistence.DonationRepository;
import com.fooddonation.persistence.LookupRepository;
import com.fooddonation.persistence.UserRepository;
import com.fooddonation.service.AuthService;
import com.fooddonation.service.DonationService;
import com.fooddonation.service.ExpiryScheduler;
import com.fooddonation.service.LookupService;
import com.fooddonation.service.ReceiptService;

import java.time.Clock;
import java.util.Map;

/**
 * Creates every object once and connects them. This is the only place that calls
 * DatabaseConnection.getInstance(); everything else gets what it needs through its constructor.
 */
public class AppContext implements AutoCloseable {
    private final DatabaseConnection db;
    private final UserRepository users;
    private final LookupRepository lookups;
    private final DonationRepository donations;
    private final AuthService auth;
    private final InAppInbox inbox;
    private final NotificationService notifications;
    private final DonationService donationService;
    private final ReceiptService receipts;
    private final LookupService lookupService;
    private final ExpiryScheduler scheduler;
    private final DonationFactory factory;
    private final Clock clock;

    // Phase 2
    private final DonationOperations donationOperations;
    private final BeneficiaryService beneficiaries;
    private final VolunteerService volunteers;
    private final EventService events;
    private final PaymentService payments;
    private final UserAdministration userAdmin;
    private final CommandInvoker commands;
    private final DonationFacade donationFacade;
    private final EventFacade eventFacade;

    public static DonationFactory createDonationFactory() {
        DonationFactory factory = new DonationFactory();
        factory.register(DonationType.COOKED, new CookedFoodCreator());
        factory.register(DonationType.REFRIGERATED, new RefrigeratedFoodCreator());
        factory.register(DonationType.FRESH, new FreshProduceCreator());
        factory.register(DonationType.PACKAGED, new PackagedFoodCreator());
        factory.register(DonationType.MONEY, new MoneyDonationCreator());
        return factory;
    }

    public AppContext(AppConfig config) {
        db = DatabaseConnection.getInstance();
        db.initialize();

        factory = createDonationFactory();
        users = new UserRepository(db);
        lookups = new LookupRepository(db);
        donations = new DonationRepository(db, factory);
        auth = new AuthService(users);

        clock = Clock.system(config.timezone());
        inbox = new InAppInbox();
        notifications = new NotificationService(Map.of(
                ChannelType.IN_APP, new InAppNotification(inbox, clock),
                ChannelType.EMAIL, new EmailNotification(config.emailLog(), clock),
                ChannelType.SMS, new SmsNotification(config.smsLog(), clock)));

        donationService = new DonationService(factory, donations, lookups, users,
                clock, config.expiryWarningWindow());
        receipts = new ReceiptService(donations, clock);
        lookupService = new LookupService(lookups);
        // observers are attached once, here
        donationService.attach(new CoordinatorNotificationObserver(notifications, users, config.coordinatorEmail()));
        donationService.attach(new DonorNotificationObserver(notifications));
        VolunteerRepository volunteerRepository = new VolunteerRepository(db, users, donations);
        donationService.attach(new VolunteerNotificationObserver(notifications, volunteerRepository));
        donationService.attach(new ReceiptObserver(receipts, notifications));

        scheduler = new ExpiryScheduler(donationService, config.expiryCheckPeriod());

        // Phase 2. Screens use the proxies and facades, never the real subjects behind them.
        donationOperations = new DonationServiceProxy(donationService);
        beneficiaries = new BeneficiaryService(new BeneficiaryRepository(db, donations), donations, clock);
        volunteers = new VolunteerService(volunteerRepository, users, notifications, clock);
        events = new EventService(new EventRepository(db, users), clock);
        payments = new PaymentService(new PaymentRepository(db), Map.of(
                PaymentMethod.ONLINE, new OnlinePaymentAdapter(new FakeBankApi()),
                PaymentMethod.CHECK, new CheckPaymentAdapter(new CheckClearingService())), clock);
        userAdmin = new AdminServiceProxy(new UserAdminService(users));
        commands = new CommandInvoker(new CommandLogRepository(db), clock);
        donationFacade = new DonationFacade(donationOperations, payments, receipts);
        eventFacade = new EventFacade(events, notifications);
    }

    /** Starts the background expiry checks. */
    public void start() {
        scheduler.start();
    }

    /** Stops the scheduler first so it can't use the database after it is closed. */
    @Override
    public void close() {
        scheduler.stop();
        db.close();
    }

    public UserRepository getUsers() {
        return users;
    }

    public LookupRepository getLookups() {
        return lookups;
    }

    public DonationRepository getDonations() {
        return donations;
    }

    public AuthService getAuth() {
        return auth;
    }

    public InAppInbox getInbox() {
        return inbox;
    }

    public NotificationService getNotifications() {
        return notifications;
    }

    public DonationFactory getFactory() {
        return factory;
    }

    public DonationService getDonationService() {
        return donationService;
    }

    public ReceiptService getReceipts() {
        return receipts;
    }

    public LookupService getLookupService() {
        return lookupService;
    }

    public ExpiryScheduler getScheduler() {
        return scheduler;
    }

    public Clock getClock() {
        return clock;
    }

    public DonationOperations getDonationOperations() {
        return donationOperations;
    }

    public BeneficiaryService getBeneficiaries() {
        return beneficiaries;
    }

    public VolunteerService getVolunteers() {
        return volunteers;
    }

    public EventService getEvents() {
        return events;
    }

    public PaymentService getPayments() {
        return payments;
    }

    public UserAdministration getUserAdmin() {
        return userAdmin;
    }

    public CommandInvoker getCommands() {
        return commands;
    }

    public DonationFacade getDonationFacade() {
        return donationFacade;
    }

    public EventFacade getEventFacade() {
        return eventFacade;
    }
}
