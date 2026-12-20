package com.fooddonation.controller;

import com.fooddonation.model.user.Skill;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.service.VolunteerService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;

import java.util.EnumMap;
import java.util.Map;

public class VolunteerSkillsController implements Refreshable {
    private final VolunteerService volunteers;
    private final Session session;
    private final Map<Skill, CheckBox> options = new EnumMap<>(Skill.class);
    private Volunteer profile;

    @FXML private FlowPane skills;
    @FXML private TextArea availability;
    @FXML private Button saveButton;
    @FXML private Label message;

    public VolunteerSkillsController(VolunteerService volunteers, Session session) {
        this.volunteers = volunteers;
        this.session = session;
    }

    @FXML
    private void initialize() {
        for (Skill skill : Skill.values()) {
            CheckBox option = new CheckBox(Formats.label(skill));
            options.put(skill, option);
            skills.getChildren().add(option);
        }
    }

    @Override
    public void refresh() {
        message.setText("");
        saveButton.setDisable(true);
        try {
            profile = volunteers.getMyProfile(session.getUser());
            options.forEach((skill, box) -> box.setSelected(profile.getSkills().contains(skill)));
            availability.setText(profile.getAvailability());
            saveButton.setDisable(false);
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void save() {
        try {
            profile.setSkills(options.keySet().stream().filter(skill -> options.get(skill).isSelected()).toList());
            profile.setAvailability(availability.getText());
            volunteers.updateProfile(session.getUser(), profile);
            Controls.ok(message, "Skills and availability saved.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }
}
