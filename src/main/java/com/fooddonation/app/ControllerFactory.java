package com.fooddonation.app;

import com.fooddonation.controller.AdminPanelController;
import com.fooddonation.controller.AuditLogController;
import com.fooddonation.controller.BeneficiariesController;
import com.fooddonation.controller.CoordinatorPanelController;
import com.fooddonation.controller.DonorPanelController;
import com.fooddonation.controller.EventsController;
import com.fooddonation.controller.InboxController;
import com.fooddonation.controller.LoginController;
import com.fooddonation.controller.LookupTablesController;
import com.fooddonation.controller.MessageLogController;
import com.fooddonation.controller.MyDonationsController;
import com.fooddonation.controller.MyEventsController;
import com.fooddonation.controller.MyTasksController;
import com.fooddonation.controller.Navigator;
import com.fooddonation.controller.PaymentsController;
import com.fooddonation.controller.ProfileController;
import com.fooddonation.controller.RegisterController;
import com.fooddonation.controller.ReviewDonationsController;
import com.fooddonation.controller.Session;
import com.fooddonation.controller.SubmitDonationController;
import com.fooddonation.controller.UserManagementController;
import com.fooddonation.controller.VolunteerAssignmentsController;
import com.fooddonation.controller.VolunteerHoursController;
import com.fooddonation.controller.VolunteerPanelController;
import com.fooddonation.controller.VolunteerRegisterController;
import com.fooddonation.controller.VolunteerSkillsController;
import javafx.util.Callback;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Creates the controller named in each FXML file and passes in what it needs, the same way
 * AppContext wires the model. Controllers never reach for globals, so each can be read on its own.
 */
public class ControllerFactory implements Callback<Class<?>, Object> {
    private final Map<Class<?>, Supplier<Object>> controllers = new HashMap<>();

    public ControllerFactory(AppContext app, AppConfig config, Session session, Navigator navigator) {
        controllers.put(LoginController.class, () -> new LoginController(app.getAuth(), session, navigator));
        controllers.put(RegisterController.class, () -> new RegisterController(app.getAuth(), session, navigator));
        controllers.put(VolunteerRegisterController.class,
                () -> new VolunteerRegisterController(app.getAuth(), session, navigator));

        controllers.put(DonorPanelController.class, () -> new DonorPanelController(session, navigator));
        controllers.put(SubmitDonationController.class,
                () -> new SubmitDonationController(app.getFactory(),
                        app.getLookupService(), app.getDonationFacade(), session));
        controllers.put(MyDonationsController.class,
                () -> new MyDonationsController(app.getDonationOperations(), app.getReceipts(), app.getPayments(), session));
        controllers.put(ProfileController.class, () -> new ProfileController(app.getAuth(), session));
        controllers.put(InboxController.class, () -> new InboxController(app.getInbox(), session));

        controllers.put(CoordinatorPanelController.class, () -> new CoordinatorPanelController(session, navigator));
        controllers.put(ReviewDonationsController.class,
                () -> new ReviewDonationsController(app.getDonationOperations(), app.getReceipts(), app.getPayments(),
                        app.getCommands(), session));
        controllers.put(LookupTablesController.class,
                () -> new LookupTablesController(app.getLookupService(), app.getCommands(), session));
        controllers.put(MessageLogController.class,
                () -> new MessageLogController(config.emailLog(), config.smsLog(), session));

        // Phase 2 pages
        controllers.put(BeneficiariesController.class,
                () -> new BeneficiariesController(app.getBeneficiaries(), session));
        controllers.put(VolunteerAssignmentsController.class,
                () -> new VolunteerAssignmentsController(app.getVolunteers(), app.getDonationOperations(), session));
        controllers.put(EventsController.class,
                () -> new EventsController(app.getEvents(), app.getEventFacade(), session));
        controllers.put(PaymentsController.class, () -> new PaymentsController(app.getPayments(), session));
        controllers.put(MyEventsController.class,
                () -> new MyEventsController(app.getEvents(), app.getEventFacade(), session));

        controllers.put(VolunteerPanelController.class, () -> new VolunteerPanelController(session, navigator));
        controllers.put(VolunteerSkillsController.class,
                () -> new VolunteerSkillsController(app.getVolunteers(), session));
        controllers.put(MyTasksController.class, () -> new MyTasksController(app.getVolunteers(), session));
        controllers.put(VolunteerHoursController.class,
                () -> new VolunteerHoursController(app.getVolunteers(), session));

        controllers.put(AdminPanelController.class, () -> new AdminPanelController(session, navigator));
        controllers.put(UserManagementController.class,
                () -> new UserManagementController(app.getUserAdmin(), session));
        controllers.put(AuditLogController.class, () -> new AuditLogController(app.getCommands(), session));
    }

    @Override
    public Object call(Class<?> type) {
        Supplier<Object> controller = controllers.get(type);
        if (controller == null) {
            throw new IllegalStateException("No controller registered for " + type.getName());
        }
        return controller.get();
    }
}
