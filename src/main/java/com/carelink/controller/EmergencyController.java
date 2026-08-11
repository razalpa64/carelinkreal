package com.carelink.controller;

import com.carelink.dao.EmergencyContactDAO;
import com.carelink.model.EmergencyContact;
import com.carelink.model.Patient;
import com.carelink.service.AuthService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

public class EmergencyController {

    @FXML private Label cardPatientName;
    @FXML private Label cardBloodGroup;
    @FXML private Label cardPhone;
    @FXML private Label cardAllergies;
    @FXML private Label cardConditions;
    @FXML private Label cardPrimaryContact;

    @FXML private TableView<EmergencyContact> contactsTable;
    @FXML private TableColumn<EmergencyContact, String> colPrimary;
    @FXML private TableColumn<EmergencyContact, String> colName;
    @FXML private TableColumn<EmergencyContact, String> colRelationship;
    @FXML private TableColumn<EmergencyContact, String> colPhone;

    @FXML private TextField nameField;
    @FXML private TextField relationshipField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private CheckBox primaryCheckBox;

    @FXML private ListView<String> emergencyScenariosList;
    @FXML private Label scenarioTitleLabel;
    @FXML private Label step1Label;
    @FXML private Label step2Label;
    @FXML private Label step3Label;
    @FXML private Label step4Label;
    @FXML private Label scenWarningLabel;

    private static class FirstAidGuide {
        String title;
        String step1;
        String step2;
        String step3;
        String step4;
        String warning;

        FirstAidGuide(String title, String step1, String step2, String step3, String step4, String warning) {
            this.title = title;
            this.step1 = step1;
            this.step2 = step2;
            this.step3 = step3;
            this.step4 = step4;
            this.warning = warning;
        }
    }

    private final List<FirstAidGuide> guides = new ArrayList<>();
    private final EmergencyContactDAO contactDAO = new EmergencyContactDAO();
    private final ObservableList<EmergencyContact> contactList = FXCollections.observableArrayList();
    private Patient currentPatient;
    private EmergencyContact activePrimaryContact;

    @FXML
    public void initialize() {
        currentPatient = AuthService.getInstance().getCurrentPatient();
        setupTable();
        loadEmergencyData();
        setupFirstAidGuides();
    }

    private void setupTable() {
        colPrimary.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().isPrimaryContact() ? "⭐ PRIMARY" : ""));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colRelationship.setCellValueFactory(new PropertyValueFactory<>("relationship"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        contactsTable.setItems(contactList);
    }

    private void loadEmergencyData() {
        if (currentPatient == null) return;

        cardPatientName.setText(currentPatient.getFullName());
        cardBloodGroup.setText(currentPatient.getBloodGroup() != null ? currentPatient.getBloodGroup() : "Unknown");
        cardPhone.setText(currentPatient.getPhone() != null ? currentPatient.getPhone() : "Not Provided");
        cardAllergies.setText(ValidationUtil.isNotEmpty(currentPatient.getAllergies()) ? currentPatient.getAllergies() : "None Reported");
        cardConditions.setText(ValidationUtil.isNotEmpty(currentPatient.getMedicalConditions()) ? currentPatient.getMedicalConditions() : "None Reported");

        try {
            List<EmergencyContact> contacts = contactDAO.findByPatientId(currentPatient.getId());
            contactList.setAll(contacts);

            activePrimaryContact = contacts.stream().filter(EmergencyContact::isPrimaryContact).findFirst().orElse(null);
            if (activePrimaryContact != null) {
                cardPrimaryContact.setText(activePrimaryContact.getName() + " (" + activePrimaryContact.getRelationship() + ") - " + activePrimaryContact.getPhone());
            } else if (!contacts.isEmpty()) {
                EmergencyContact fallback = contacts.get(0);
                cardPrimaryContact.setText(fallback.getName() + " (" + fallback.getRelationship() + ") - " + fallback.getPhone());
                activePrimaryContact = fallback;
            } else {
                cardPrimaryContact.setText("No emergency contact set");
                activePrimaryContact = null;
            }
        } catch (Exception e) {
            AlertUtil.showError("Data Error", "Could not load emergency contacts: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddContact(ActionEvent event) {
        String name = nameField.getText();
        String rel = relationshipField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        boolean isPrimary = primaryCheckBox.isSelected();

        if (!ValidationUtil.isNotEmpty(name) || !ValidationUtil.isNotEmpty(rel) || !ValidationUtil.isNotEmpty(phone)) {
            AlertUtil.showError("Validation Error", "Name, relationship, and phone number are required.");
            return;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            AlertUtil.showError("Validation Error", "Please enter a valid phone number.");
            return;
        }

        try {
            EmergencyContact contact = new EmergencyContact(0, currentPatient.getId(), name.trim(), rel.trim(), phone.trim(), email != null ? email.trim() : null, 1, isPrimary);
            contactDAO.createContact(contact);

            nameField.clear();
            relationshipField.clear();
            phoneField.clear();
            emailField.clear();
            primaryCheckBox.setSelected(false);

            loadEmergencyData();
            AlertUtil.showInfo("Success", "Emergency contact added.");
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not add contact: " + e.getMessage());
        }
    }

    @FXML
    private void handleSetPrimary(ActionEvent event) {
        EmergencyContact selected = contactsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select a contact from the list.");
            return;
        }
        try {
            contactDAO.setPrimaryContact(currentPatient.getId(), selected.getId());
            loadEmergencyData();
            AlertUtil.showInfo("Updated", selected.getName() + " is now set as the primary emergency contact.");
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not update primary contact: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteContact(ActionEvent event) {
        EmergencyContact selected = contactsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select a contact to delete.");
            return;
        }
        if (AlertUtil.showConfirmation("Delete Contact", "Are you sure you want to delete " + selected.getName() + "?")) {
            try {
                contactDAO.deleteContact(selected.getId());
                loadEmergencyData();
            } catch (Exception e) {
                AlertUtil.showError("Error", "Could not delete contact: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCallContact(ActionEvent event) {
        if (activePrimaryContact != null) {
            AlertUtil.showInfo("Emergency Call Triggered", "Initiating call to " + activePrimaryContact.getName() + " at " + activePrimaryContact.getPhone());
        } else {
            AlertUtil.showWarning("No Contact", "Please add a primary emergency contact first.");
        }
    }
 
    private void setupFirstAidGuides() {
        guides.add(new FirstAidGuide(
                "Cardiopulmonary Resuscitation (CPR)",
                "Step 1: Check the scene for safety and tap the victim's shoulder to check responsiveness.",
                "Step 2: Call emergency services (112 or 102) immediately if they do not respond.",
                "Step 3: Place hands in the center of the chest and perform hard, fast compressions (100-120 per minute).",
                "Step 4: Push down at least 2 inches. Allow the chest to rise completely between compressions.",
                "⚠️ Warning: Do not perform CPR unless the person is unresponsive and not breathing normally."
        ));
        guides.add(new FirstAidGuide(
                "Heart Attack",
                "Step 1: Call emergency services (112 or 102) immediately. Every second counts.",
                "Step 2: Have the patient sit down, rest, and keep them calm to reduce heart strain.",
                "Step 3: Loosen any tight clothing around the neck and chest.",
                "Step 4: Ask if they take nitroglycerin or offer an aspirin to chew (if they are not allergic).",
                "⚠️ Warning: Do NOT leave the patient alone, and do NOT give them anything to drink."
        ));
        guides.add(new FirstAidGuide(
                "Choking (Heimlich Maneuver)",
                "Step 1: Stand behind the person, wrap your arms around their waist, and lean them forward slightly.",
                "Step 2: Make a fist with one hand and place it slightly above the person's navel.",
                "Step 3: Grasp your fist with the other hand and press hard into the abdomen with a quick upward thrust.",
                "Step 4: Repeat thrusts until the blockage is dislodged or the person becomes unconscious.",
                "⚠️ Warning: Do NOT perform abdominal thrusts on infants under 1 year old or pregnant women (use chest thrusts instead)."
        ));
        guides.add(new FirstAidGuide(
                "Severe Bleeding",
                "Step 1: Place a clean cloth or sterile bandage directly over the wound.",
                "Step 2: Apply firm, continuous pressure with your hands to stop the blood flow.",
                "Step 3: Elevate the bleeding limb above the level of the heart if possible.",
                "Step 4: Secure the bandage in place and seek immediate surgical care.",
                "⚠️ Warning: Do NOT remove the bandage if it gets soaked; just apply another clean layer on top."
        ));
        guides.add(new FirstAidGuide(
                "Chemical/Thermal Burns",
                "Step 1: Cool the burn immediately under cool, running tap water for 10 to 20 minutes.",
                "Step 2: Remove any jewelry or tight clothing near the burned area before it starts swelling.",
                "Step 3: Cover the burn loosely with clean, non-stick cling wrap or sterile dressing.",
                "Step 4: Keep the patient warm and seek emergency medical care.",
                "⚠️ Warning: Do NOT apply ice, butter, toothpaste, or ointments as they trap heat and invite infection."
        ));
 
        // Populate scenarios list
        ObservableList<String> titles = FXCollections.observableArrayList();
        for (FirstAidGuide g : guides) {
            titles.add(g.title);
        }
        emergencyScenariosList.setItems(titles);
 
        // Bind selection change
        emergencyScenariosList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            displayGuide(newVal);
        });
 
        // Select first by default
        emergencyScenariosList.getSelectionModel().select(0);
    }
 
    private void displayGuide(String title) {
        if (title == null) return;
        for (FirstAidGuide g : guides) {
            if (g.title.equals(title)) {
                scenarioTitleLabel.setText(g.title);
                step1Label.setText(g.step1);
                step2Label.setText(g.step2);
                step3Label.setText(g.step3);
                step4Label.setText(g.step4);
                scenWarningLabel.setText(g.warning);
                break;
            }
        }
    }
}
