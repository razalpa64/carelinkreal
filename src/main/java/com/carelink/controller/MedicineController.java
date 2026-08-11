package com.carelink.controller;

import com.carelink.model.Medicine;
import com.carelink.model.Patient;
import com.carelink.service.AuthService;
import com.carelink.service.MedicineService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MedicineController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;

    @FXML private TableView<Medicine> medicineTable;
    @FXML private TableColumn<Medicine, String> colName;
    @FXML private TableColumn<Medicine, String> colDosage;
    @FXML private TableColumn<Medicine, String> colFrequency;
    @FXML private TableColumn<Medicine, String> colInstructions;
    @FXML private TableColumn<Medicine, Integer> colQuantity;
    @FXML private TableColumn<Medicine, String> colStatus;
    @FXML private TableColumn<Medicine, String> colStartDate;
    @FXML private TableColumn<Medicine, String> colEndDate;

    @FXML private VBox formCard;
    @FXML private Label formTitle;
    @FXML private TextField nameField;
    @FXML private TextField dosageField;
    @FXML private ComboBox<String> frequencyCombo;
    @FXML private TextField timeField;
    @FXML private ComboBox<String> foodRelationCombo;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField quantityField;
    @FXML private TextField thresholdField;
    @FXML private TextField instructionsField;
    @FXML private CheckBox reminderCheckBox;
    @FXML private Button saveButton;

    private final MedicineService medicineService = new MedicineService();
    private final ObservableList<Medicine> masterList = FXCollections.observableArrayList();
    private final ObservableList<Medicine> filteredList = FXCollections.observableArrayList();
    private Medicine editingMedicine = null;
    private Patient currentPatient;

    @FXML
    public void initialize() {
        currentPatient = AuthService.getInstance().getCurrentPatient();

        frequencyCombo.setItems(FXCollections.observableArrayList(
                "ONCE_DAILY", "TWICE_DAILY", "THREE_TIMES_DAILY", "CUSTOM"
        ));
        frequencyCombo.setValue("ONCE_DAILY");

        foodRelationCombo.setItems(FXCollections.observableArrayList(
                "After Eating Food (Post-Meal)",
                "Before Eating Food (Pre-Meal)",
                "With Food / Meals",
                "No Food Preference"
        ));
        foodRelationCombo.setValue("After Eating Food (Post-Meal)");

        filterCombo.setItems(FXCollections.observableArrayList(
                "All Medicines", "Active Doses", "Low Stock Alert", "Expired"
        ));
        filterCombo.setValue("All Medicines");
        filterCombo.setOnAction(e -> applyFilter());

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());

        setupTable();
        loadMedicines();

        medicineTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });
    }

    private void setupTable() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDosage.setCellValueFactory(cellData -> {
            String d = cellData.getValue().getDosage();
            return new SimpleStringProperty(ValidationUtil.isNotEmpty(d) ? d : "N/A");
        });
        colFrequency.setCellValueFactory(new PropertyValueFactory<>("frequency"));
        colInstructions.setCellValueFactory(cellData -> {
            String inst = cellData.getValue().getInstructions();
            return new SimpleStringProperty(ValidationUtil.isNotEmpty(inst) ? inst : "No specific notes");
        });
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colStartDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStartDate() != null ? cellData.getValue().getStartDate().toString() : ""));
        colEndDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEndDate() != null ? cellData.getValue().getEndDate().toString() : "Indefinite"));

        colStatus.setCellValueFactory(cellData -> {
            Medicine m = cellData.getValue();
            if (m.isExpired()) return new SimpleStringProperty("🔴 EXPIRED");
            if (m.isLowStock()) return new SimpleStringProperty("⚠️ LOW STOCK (" + m.getQuantity() + ")");
            return new SimpleStringProperty("🟢 OK");
        });

        medicineTable.setItems(filteredList);
    }

    private void loadMedicines() {
        if (currentPatient == null) return;
        try {
            List<Medicine> list = medicineService.getMedicinesByPatient(currentPatient.getId());
            masterList.setAll(list);
            applyFilter();
        } catch (Exception e) {
            AlertUtil.showError("Error", "Failed to load medicines: " + e.getMessage());
        }
    }

    private void applyFilter() {
        String filter = filterCombo.getValue();
        String search = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";

        List<Medicine> result = new ArrayList<>();
        for (Medicine m : masterList) {
            boolean matchesSearch = search.isEmpty() ||
                    m.getName().toLowerCase().contains(search) ||
                    (m.getInstructions() != null && m.getInstructions().toLowerCase().contains(search));

            if (!matchesSearch) continue;

            if ("Active Doses".equals(filter) && (m.isExpired() || m.isLowStock())) continue;
            if ("Low Stock Alert".equals(filter) && !m.isLowStock()) continue;
            if ("Expired".equals(filter) && !m.isExpired()) continue;

            result.add(m);
        }
        filteredList.setAll(result);
    }

    @FXML
    private void handleNewMedicine(ActionEvent event) {
        editingMedicine = null;
        formTitle.setText("Add New Medicine");
        nameField.clear();
        dosageField.clear();
        frequencyCombo.setValue("ONCE_DAILY");
        timeField.setText("14:00"); // Default 2:00 PM
        foodRelationCombo.setValue("After Eating Food (Post-Meal)");
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(null);
        quantityField.setText("30");
        thresholdField.setText("5");
        instructionsField.clear();
        reminderCheckBox.setSelected(true);
        medicineTable.getSelectionModel().clearSelection();
    }

    private void populateForm(Medicine m) {
        editingMedicine = m;
        formTitle.setText("Edit Medicine - " + m.getName());
        nameField.setText(m.getName());
        dosageField.setText(m.getDosage() != null ? m.getDosage() : "");
        frequencyCombo.setValue(m.getFrequency());

        // Extract reminder time from existing schedules if present
        if (m.getSchedules() != null && !m.getSchedules().isEmpty()) {
            LocalTime t = m.getSchedules().get(0).getReminderTime();
            if (t != null) {
                timeField.setText(t.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")));
            } else {
                timeField.setText("14:00");
            }
        } else {
            timeField.setText("14:00");
        }

        String fullInst = m.getInstructions() != null ? m.getInstructions() : "";
        if (fullInst.startsWith("[") && fullInst.contains("]")) {
            int closeBracket = fullInst.indexOf("]");
            String timingPart = fullInst.substring(1, closeBracket).trim();
            String notesPart = fullInst.substring(closeBracket + 1).trim();

            boolean matched = false;
            for (String item : foodRelationCombo.getItems()) {
                if (item.equalsIgnoreCase(timingPart) || item.toLowerCase().contains(timingPart.toLowerCase()) || timingPart.toLowerCase().contains(item.toLowerCase())) {
                    foodRelationCombo.setValue(item);
                    matched = true;
                    break;
                }
            }
            if (!matched) foodRelationCombo.setValue("After Eating Food (Post-Meal)");
            instructionsField.setText(notesPart);
        } else {
            foodRelationCombo.setValue("After Eating Food (Post-Meal)");
            instructionsField.setText(fullInst);
        }

        startDatePicker.setValue(m.getStartDate());
        endDatePicker.setValue(m.getEndDate());
        quantityField.setText(String.valueOf(m.getQuantity()));
        thresholdField.setText(String.valueOf(m.getRefillThreshold()));
        reminderCheckBox.setSelected(m.isReminderEnabled());
    }

    @FXML
    private void handleSaveMedicine(ActionEvent event) {
        String name = nameField.getText();
        String dosage = dosageField.getText() != null ? dosageField.getText().trim() : "";
        String freq = frequencyCombo.getValue();
        String rawTime = timeField.getText() != null ? timeField.getText().trim() : "";
        String foodRelation = foodRelationCombo.getValue();
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        String rawNotes = instructionsField.getText() != null ? instructionsField.getText().trim() : "";
        boolean reminder = reminderCheckBox.isSelected();

        if (!ValidationUtil.isNotEmpty(name)) {
            AlertUtil.showError("Validation Error", "Medicine name is required.");
            return;
        }
        if (start == null) {
            AlertUtil.showError("Validation Error", "Start date is required.");
            return;
        }
        if (!ValidationUtil.isValidDateRange(start, end)) {
            AlertUtil.showError("Validation Error", "End date cannot be before start date.");
            return;
        }

        // Combine Food Relation prefix with instructions
        String finalInstructions;
        String relationLabel = foodRelation != null ? foodRelation.replaceAll("\\s*\\(.*\\)", "") : "After Food";
        if (ValidationUtil.isNotEmpty(rawNotes)) {
            finalInstructions = "[" + relationLabel + "] " + rawNotes;
        } else {
            finalInstructions = "[" + relationLabel + "]";
        }

        int qty = 30;
        int threshold = 5;
        try {
            qty = Integer.parseInt(quantityField.getText().trim());
            threshold = Integer.parseInt(thresholdField.getText().trim());
        } catch (NumberFormatException e) {
            AlertUtil.showError("Validation Error", "Quantity and threshold must be valid numbers.");
            return;
        }

        List<LocalTime> times = calculateScheduleTimes(rawTime, freq);

        try {
            if (editingMedicine == null) {
                Medicine newMed = new Medicine(0, currentPatient.getId(), name.trim(), dosage, freq, finalInstructions, start, end, qty, threshold, reminder);
                medicineService.addMedicine(newMed, times);
                AlertUtil.showInfo("Success", "Medicine added to inventory.");
            } else {
                editingMedicine.setName(name.trim());
                editingMedicine.setDosage(dosage);
                editingMedicine.setFrequency(freq);
                editingMedicine.setStartDate(start);
                editingMedicine.setEndDate(end);
                editingMedicine.setQuantity(qty);
                editingMedicine.setRefillThreshold(threshold);
                editingMedicine.setInstructions(finalInstructions);
                editingMedicine.setReminderEnabled(reminder);

                medicineService.updateMedicine(editingMedicine, times);
                AlertUtil.showInfo("Success", "Medicine updated successfully.");
            }
            loadMedicines();
            handleNewMedicine(null);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not save medicine: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefillStock(ActionEvent event) {
        Medicine selected = medicineTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select a medicine to refill.");
            return;
        }
        try {
            int newQty = selected.getQuantity() + 10;
            selected.setQuantity(newQty);
            medicineService.updateMedicine(selected, calculateScheduleTimes(selected.getFrequency()));
            loadMedicines();
            AlertUtil.showInfo("Refilled", "Added 10 doses to " + selected.getName() + ". New Stock: " + newQty);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Failed to update stock: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteMedicine(ActionEvent event) {
        Medicine selected = medicineTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select a medicine to delete.");
            return;
        }
        if (AlertUtil.showConfirmation("Delete Medicine", "Are you sure you want to delete " + selected.getName() + "?")) {
            try {
                medicineService.deleteMedicine(selected.getId());
                loadMedicines();
                handleNewMedicine(null);
            } catch (Exception e) {
                AlertUtil.showError("Error", "Could not delete medicine: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancelForm(ActionEvent event) {
        handleNewMedicine(null);
    }

    private List<LocalTime> calculateScheduleTimes(String frequency) {
        return calculateScheduleTimes(null, frequency);
    }

    private List<LocalTime> calculateScheduleTimes(String rawTime, String frequency) {
        List<LocalTime> times = new ArrayList<>();
        LocalTime parsed = parseSingleTime(rawTime);

        if (parsed != null) {
            times.add(parsed);
            if ("TWICE_DAILY".equalsIgnoreCase(frequency)) {
                times.add(parsed.plusHours(12));
            } else if ("THREE_TIMES_DAILY".equalsIgnoreCase(frequency)) {
                times.add(parsed.plusHours(6));
                times.add(parsed.plusHours(12));
            }
        } else {
            if ("ONCE_DAILY".equalsIgnoreCase(frequency)) {
                times.add(LocalTime.of(8, 0));
            } else if ("TWICE_DAILY".equalsIgnoreCase(frequency)) {
                times.add(LocalTime.of(8, 0));
                times.add(LocalTime.of(20, 0));
            } else if ("THREE_TIMES_DAILY".equalsIgnoreCase(frequency)) {
                times.add(LocalTime.of(8, 0));
                times.add(LocalTime.of(14, 0));
                times.add(LocalTime.of(20, 0));
            } else {
                times.add(LocalTime.of(9, 0));
            }
        }
        return times;
    }

    private LocalTime parseSingleTime(String input) {
        if (input == null || input.isBlank()) return null;
        String s = input.trim().toUpperCase();

        try {
            if (s.matches("^\\d{1,2}:\\d{2}$")) {
                String[] parts = s.split(":");
                int h = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]);
                if (h >= 0 && h < 24 && m >= 0 && m < 60) {
                    return LocalTime.of(h, m);
                }
            }

            boolean isPM = s.contains("PM");
            boolean isAM = s.contains("AM");
            s = s.replace("PM", "").replace("AM", "").trim();

            if (s.contains(":")) {
                String[] parts = s.split(":");
                int h = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]);
                if (isPM && h < 12) h += 12;
                if (isAM && h == 12) h = 0;
                if (h >= 0 && h < 24 && m >= 0 && m < 60) {
                    return LocalTime.of(h, m);
                }
            } else if (s.matches("^\\d{1,2}$")) {
                int h = Integer.parseInt(s);
                if (isPM && h < 12) h += 12;
                if (isAM && h == 12) h = 0;
                if (h >= 0 && h < 24) {
                    return LocalTime.of(h, 0);
                }
            }
        } catch (Exception ignored) {}

        return null;
    }
}
