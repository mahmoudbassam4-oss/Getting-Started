import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher extends Application {

    private int currentIndex = 0;
    private int currentTreatmentIndex = 0;
    private int currentMedicationIndex = 0;
    private int currentSymptomIndex = 0;

    private int treatmentCount = 0;
    private int medicationCount = 0;
    private int symptomCount = 0;


    private PatientManager patientManager = new PatientManager();
    private ConditionManagement conditionManager = new ConditionManagement(new DoubleLinkedList<>());
    private TreatMedicManagement tmManager = new TreatMedicManagement();
    private SymptomsManager symptomsManager = new SymptomsManager(patientManager);

    private TableView<Patients> patientTable = new TableView<>();
    private TableView<Conditions> conditionTable = new TableView<>();
    private TableView<Treatment> treatmentTable = new TableView<>();
    private TableView<Medication> medicationTable = new TableView<>();
    private TableView<Symptoms> symptomTable = new TableView<>();


    private ComboBox<String> treatmentSortBox = new ComboBox<>();


    @Override
    public void start(Stage stage) {

        // load files data at start
        loadDataFromFiles();

        // setup table columns
        setupPatientTable();
        setupConditionTable();
        setupTreatmentTable();
        setupMedicationTable();
        setupSymptomTable();

        // build all tabs
        TabPane tabs = new TabPane();
        tabs.getTabs().add(buildPatientTab());
        tabs.getTabs().add(buildConditionTab());
        tabs.getTabs().add(buildTreatmentTab());
        tabs.getTabs().add(buildMedicationTab());
        tabs.getTabs().add(buildSymptomTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane(tabs);
        Scene scene = new Scene(root, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Medical Monitoring System");
        stage.show();

        // refresh all data views
        refreshPatients();
        refreshTreatments();
        refreshMedications();
        refreshSymptoms();
    }

    // this method loads patients, conditions, treatments and medications from files
    // time complexity: o(1) depending on file sizes
    private void loadDataFromFiles() {
        try {
            patientManager.loadPatients("patients.txt");
            conditionManager.loadConditions("conditions.txt");
            tmManager.loadTreatments("treatments.txt", patientManager);
            tmManager.loadMedications("medications.txt", patientManager);
            symptomsManager.loadSymptoms("Symptoms.txt");

        } catch (IOException e) {
            System.out.println("File loading error: " + e.getMessage());
        }
    }

    // build the patient tab ui
    private Tab buildPatientTab() {
        Tab tab = new Tab("Patients");
        BorderPane pane = new BorderPane();

        pane.setCenter(patientTable);

        // form to add or update patient
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField idF = new TextField();
        TextField nameF = new TextField();
        TextField ageF = new TextField();
        TextField condF = new TextField();
        Label msg = new Label();

        form.add(new Label("ID:"), 0, 0);
        form.add(idF, 1, 0);
        form.add(new Label("Name:"), 0, 1);
        form.add(nameF, 1, 1);
        form.add(new Label("Age:"), 0, 2);
        form.add(ageF, 1, 2);
        form.add(new Label("Condition:"), 0, 3);
        form.add(condF, 1, 3);
        form.add(msg, 0, 4, 4, 1);

        // buttons row
        HBox btnBox = new HBox(12);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        Button addBtn = new Button("Add");
        Button delBtn = new Button("Delete by ID");
        Button updateBtn = new Button("Update");
        Button prevBtn = new Button("Previous");
        Button nextBtn = new Button("Next");
        Button treatReportBtn = new Button("Patient Treatment Report");

        btnBox.getChildren().addAll(addBtn, delBtn, updateBtn, prevBtn, nextBtn, treatReportBtn);

        VBox bottom = new VBox(10, form, btnBox);
        bottom.setPadding(new Insets(10));
        pane.setBottom(bottom);

        // open new window to add patient
        addBtn.setOnAction(e -> new AddPatientButton(patientManager).show());

        // open update window
        updateBtn.setOnAction(e -> new UpdatePatientButton(patientManager).show());

        // delete a patient by id
        delBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idF.getText().trim());
                boolean ok = patientManager.deletePatient(id);
                msg.setText(ok ? "Patient deleted." : "Patient not found.");

                refreshPatients();
                refreshTreatments();
                refreshMedications();

            } catch (NumberFormatException ex) {
                msg.setText("Enter valid ID to delete.");
            }
        });

        // show previous patient record
        prevBtn.setOnAction(e -> {
            if (patientManager.getPatients().length == 0)
                return;
            if (currentIndex > 0)
                currentIndex--;
            updateCurrentPatientView();
        });

        // show next patient record
        nextBtn.setOnAction(e -> {
            if (patientManager.getPatients().length == 0)
                return;
            if (currentIndex < patientManager.getPatients().length - 1)
                currentIndex++;
            updateCurrentPatientView();
        });

        // open treatment report
        treatReportBtn.setOnAction(e ->
                new PatientTreatmentReport(patientManager).show()
        );

        tab.setContent(pane);
        return tab;
    }

    // show only the current patient in the table
    // this loop runs o(n) where n = number of patients
    private void updateCurrentPatientView() {
        ObservableList<Patients> list = FXCollections.observableArrayList();
        Node<Patients> ptr = patientManager.getPatients().getHead();
        int i = 0;

        while (ptr != null) {
            if (i == currentIndex) {
                list.add(ptr.data);
                break;
            }
            i++;
            ptr = ptr.next;
        }
        patientTable.setItems(list);
    }

    // build condition tab
    private Tab buildConditionTab() {
        Tab tab = new Tab("Conditions");
        BorderPane pane = new BorderPane();
        pane.setCenter(conditionTable);

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField nameF = new TextField();
        Label msg = new Label();

        TextField treatsF = new TextField();
        TextField medsF = new TextField();

        form.add(new Label("Condition Name:"), 0, 0);
        form.add(nameF, 1, 0);
        form.add(msg, 0, 3, 3, 1);

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        Button addBtn = new Button("Add");
        Button delBtn = new Button("Delete");
        Button reportBtn = new Button("Condition Summary");
        btnBox.getChildren().addAll(addBtn, delBtn, reportBtn);

        VBox bottom = new VBox(10, form, btnBox);
        bottom.setPadding(new Insets(10));
        pane.setBottom(bottom);

        // open add condition window
        addBtn.setOnAction(e -> new AddConditionButton(conditionManager).show());

        // delete condition
        delBtn.setOnAction(e -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) {
                msg.setText("Enter name to delete.");
                return;
            }
            Conditions c = conditionManager.searchCondition(name);
            if (c != null) {
                conditionManager.getConditions().remove(c);
                msg.setText("Condition deleted.");
            } else {
                msg.setText("Not found.");
            }
        });



        tab.setContent(pane);
        return tab;
    }

    // build treatment tab
    private Tab buildTreatmentTab() {
        Tab tab = new Tab("Treatments");
        BorderPane pane = new BorderPane();
        pane.setCenter(treatmentTable);

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField pidF = new TextField();
        TextField tidF = new TextField();
        TextField typeF = new TextField();
        TextField startF = new TextField();
        TextField endF = new TextField();
        Label msg = new Label();

        form.add(new Label("Patient ID:"), 0, 0);
        form.add(pidF, 1, 0);
        form.add(new Label("Treatment ID:"), 0, 1);
        form.add(tidF, 1, 1);
        form.add(new Label("Type:"), 0, 2);
        form.add(typeF, 1, 2);
        form.add(new Label("Start:"), 0, 3);
        form.add(startF, 1, 3);
        form.add(new Label("End:"), 0, 4);
        form.add(endF, 1, 4);
        form.add(msg, 0, 5, 3, 1);

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        Button addBtn = new Button("Add");
        Button delBtn = new Button("Delete by ID");
        Button reportBtn = new Button("Treatment Report");
        Button prevBtn = new Button("Previous");
        Button nextBtn = new Button("Next");

// combobox for sorting treatments
        Label sortLabel = new Label("Sort by:");
        treatmentSortBox.getItems().addAll("none", "type", "date");
        treatmentSortBox.setValue("none");

// when user changes sort option, apply sorting
        treatmentSortBox.setOnAction(e -> applyTreatmentSort());

        btnBox.getChildren().addAll(
                sortLabel, treatmentSortBox,
                addBtn, delBtn, reportBtn,
                prevBtn, nextBtn
        );

// prev treatment
        prevBtn.setOnAction(e -> {
            if (treatmentCount == 0) return;
            if (currentTreatmentIndex > 0) {
                currentTreatmentIndex--;
                updateCurrentTreatmentView();
            }
        });

// next treatment
        nextBtn.setOnAction(e -> {
            if (treatmentCount == 0) return;
            if (currentTreatmentIndex < treatmentCount - 1) {
                currentTreatmentIndex++;
                updateCurrentTreatmentView();
            }
        });

        VBox bottom = new VBox(10, form, btnBox);
        bottom.setPadding(new Insets(10));
        pane.setBottom(bottom);

        // add treatment to patient
        addBtn.setOnAction(e -> {
            try {
                String pidText = pidF.getText().trim();
                String tid = tidF.getText().trim();
                String type = typeF.getText().trim();
                String start = startF.getText().trim();
                String end = endF.getText().trim();

                if (tid.isEmpty() || type.isEmpty() || start.isEmpty() || end.isEmpty()) {
                    msg.setText("fill all treatment fields.");
                    return;
                }

                Treatment t = new Treatment(tid, type, start, end);

                if (pidText.isEmpty()) {
                    tmManager.addGlobalTreatment(t);
                } else {
                    // patient id given → attach to that patient
                    int pid = Integer.parseInt(pidText);
                    Patients p = patientManager.searchById(pid);
                    if (p == null) {
                        msg.setText("patient not found.");
                        return;
                    }
                    tmManager.addTreatment(patientManager, p, t);
                }

                // apply sorting if you use it
                applyTreatmentSort();
                refreshTreatments();

                tidF.clear();
                typeF.clear();
                startF.clear();
                endF.clear();
                msg.setText("treatment added.");

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });

// delete treatment (from patient or global)
        delBtn.setOnAction(e -> {
            try {
                String pidText = pidF.getText().trim();
                String tid = tidF.getText().trim();

                if (tid.isEmpty()) {
                    msg.setText("enter treatment id to delete.");
                    return;
                }

                if (pidText.isEmpty()) {
                    // no patient id → delete from global list only
                    tmManager.deleteGlobalTreatment(tid);
                } else {
                    int pid = Integer.parseInt(pidText);
                    Patients p = patientManager.searchById(pid);
                    if (p == null) {
                        msg.setText("patient not found.");
                        return;
                    }
                    tmManager.deleteTreatment(p, tid);
                }

                applyTreatmentSort();
                refreshTreatments();
                msg.setText("delete attempted.");

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });

        // show treatment report
        reportBtn.setOnAction(e ->
                new PatientTreatmentReport(patientManager).show()
        );

        tab.setContent(pane);
        return tab;
    }


    // build medication tab
    private Tab buildMedicationTab() {
        Tab tab = new Tab("Medications");
        BorderPane pane = new BorderPane();
        pane.setCenter(medicationTable);

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField pidF = new TextField();
        TextField midF = new TextField();
        TextField nameF = new TextField();
        TextField doseF = new TextField();
        TextField freqF = new TextField();
        Label msg = new Label();

        form.add(new Label("Patient ID:"), 0, 0);
        form.add(pidF, 1, 0);
        form.add(new Label("Med ID:"), 0, 1);
        form.add(midF, 1, 1);
        form.add(new Label("Name:"), 0, 2);
        form.add(nameF, 1, 2);
        form.add(new Label("Dosage:"), 0, 3);
        form.add(doseF, 1, 3);
        form.add(new Label("Frequency:"), 0, 4);
        form.add(freqF, 1, 4);
        form.add(msg, 0, 5, 3, 1);

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        Button addBtn = new Button("Add");
        Button delBtn = new Button("Delete by ID");
        Button reportBtn = new Button("Medication Adherence");
        Button prevBtn = new Button("Previous");
        Button nextBtn = new Button("Next");
        btnBox.getChildren().addAll(addBtn, delBtn, reportBtn, prevBtn, nextBtn);

// prev medication
        prevBtn.setOnAction(e -> {
            if (medicationCount == 0) return;
            if (currentMedicationIndex > 0) {
                currentMedicationIndex--;
                updateCurrentMedicationView();
            }
        });

// next medication
        nextBtn.setOnAction(e -> {
            if (medicationCount == 0) return;
            if (currentMedicationIndex < medicationCount - 1) {
                currentMedicationIndex++;
                updateCurrentMedicationView();
            }
        });


        VBox bottom = new VBox(10, form, btnBox);
        bottom.setPadding(new Insets(10));
        pane.setBottom(bottom);

        // add medication to patient
        // add medication
        addBtn.setOnAction(e -> {
            try {
                String pidText = pidF.getText().trim();
                String mid = midF.getText().trim();
                String name = nameF.getText().trim();
                String dose = doseF.getText().trim();
                String freq = freqF.getText().trim();

                if (mid.isEmpty() || name.isEmpty() || dose.isEmpty() || freq.isEmpty()) {
                    msg.setText("fill all medication fields.");
                    return;
                }

                Medication m = new Medication(mid, name, dose, freq);

                if (pidText.isEmpty()) {
                    // no id → add to global list
                    tmManager.addGlobalMedication(m);
                } else {
                    int pid = Integer.parseInt(pidText);
                    Patients p = patientManager.searchById(pid);
                    if (p == null) {
                        msg.setText("patient not found.");
                        return;
                    }
                    tmManager.addMedication(p, m);
                }

                refreshMedications();
                midF.clear();
                nameF.clear();
                doseF.clear();
                freqF.clear();
                msg.setText("medication added.");

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });

// delete medication
        delBtn.setOnAction(e -> {
            try {
                String pidText = pidF.getText().trim();
                String mid = midF.getText().trim();

                if (mid.isEmpty()) {
                    msg.setText("enter medication id to delete.");
                    return;
                }

                if (pidText.isEmpty()) {
                    // delete from global list
                    tmManager.deleteGlobalMedication(mid);
                } else {
                    int pid = Integer.parseInt(pidText);
                    Patients p = patientManager.searchById(pid);
                    if (p == null) {
                        msg.setText("patient not found.");
                        return;
                    }
                    tmManager.deleteMedication(p, mid);
                }

                refreshMedications();
                msg.setText("delete attempted.");

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });


        // show medication report
        reportBtn.setOnAction(e ->
                new MedicationAdherenceReport(patientManager).show()
        );

        tab.setContent(pane);
        return tab;
    }
    private Tab buildSymptomTab() {
        Tab tab = new Tab("Symptoms");
        BorderPane pane = new BorderPane();

        // center = table with all symptoms
        pane.setCenter(symptomTable);

        // form to add / delete a symptom
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField pidF = new TextField();
        TextField descF = new TextField();
        TextField dateF = new TextField();
        Label msg = new Label();

        form.add(new Label("Patient ID:"), 0, 0);
        form.add(pidF, 1, 0);

        form.add(new Label("Description:"), 0, 1);
        form.add(descF, 1, 1);

        form.add(new Label("Date:"), 0, 2);
        form.add(dateF, 1, 2);

        form.add(msg, 0, 3, 3, 1);

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        Button addBtn = new Button("Add");
        Button delBtn = new Button("Delete");
        Button reportBtn = new Button("Symptom History Report");
        Button prevBtn = new Button("Previous");
        Button nextBtn = new Button("Next");

        btnBox.getChildren().addAll(addBtn, delBtn, reportBtn, prevBtn, nextBtn);

// prev symptom
        prevBtn.setOnAction(e -> {
            if (symptomCount == 0) return;
            if (currentSymptomIndex > 0) {
                currentSymptomIndex--;
                updateCurrentSymptomView();
            }
        });

// next symptom
        nextBtn.setOnAction(e -> {
            if (symptomCount == 0) return;
            if (currentSymptomIndex < symptomCount - 1) {
                currentSymptomIndex++;
                updateCurrentSymptomView();
            }
        });


        VBox bottom = new VBox(10, form, btnBox);
        bottom.setPadding(new Insets(10));
        pane.setBottom(bottom);

        // add symptom button
        addBtn.setOnAction(e -> {
            try {
                int pid = Integer.parseInt(pidF.getText().trim());
                String desc = descF.getText().trim();
                String date = dateF.getText().trim();

                if (desc.isEmpty() || date.isEmpty()) {
                    msg.setText("enter description and date.");
                    return;
                }

                boolean ok = symptomsManager.addSymptom(pid, desc, date);
                if (!ok) {
                    msg.setText("patient not found.");
                    return;
                }

                refreshSymptoms();
                descF.clear();
                dateF.clear();
                msg.setText("symptom added.");

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });

        // delete symptom button
        delBtn.setOnAction(e -> {
            try {
                int pid = Integer.parseInt(pidF.getText().trim());
                String desc = descF.getText().trim();
                String date = dateF.getText().trim();

                if (desc.isEmpty() || date.isEmpty()) {
                    msg.setText("enter description and date to delete.");
                    return;
                }

                boolean ok = symptomsManager.deleteSymptom(pid, desc, date);
                if (ok) {
                    msg.setText("symptom deleted.");
                } else {
                    msg.setText("symptom not found.");
                }

                refreshSymptoms();

            } catch (NumberFormatException ex) {
                msg.setText("invalid patient id.");
            }
        });

        // open symptom history report window (like your other reports)
        reportBtn.setOnAction(e ->
                new SymptomHistoryReport(patientManager).show()
        );

        tab.setContent(pane);
        return tab;
    }


    // create patient table columns
    private void setupPatientTable() {
        TableColumn<Patients, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());

        TableColumn<Patients, String> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> c.getValue().nameProperty());

        TableColumn<Patients, Number> age = new TableColumn<>("Age");
        age.setCellValueFactory(c -> c.getValue().ageProperty());

        TableColumn<Patients, String> cond = new TableColumn<>("Condition");
        cond.setCellValueFactory(c -> c.getValue().conditionProperty());

        patientTable.getColumns().addAll(id, name, age, cond);
    }

    // create condition table columns
    private void setupConditionTable() {
        TableColumn<Conditions, String> name = new TableColumn<>("Condition");
        name.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        TableColumn<Conditions, String> treats = new TableColumn<>("Rec. Treatments");
        treats.setCellValueFactory(c -> {
            StringBuilder sb = new StringBuilder();

            // loop through recommended treatments, time complexity o(t)
            Node<String> ptr = c.getValue().getRecTreatments().getHead();
            while (ptr != null) {
                sb.append(ptr.data);
                if (ptr.next != null) sb.append(", ");
                ptr = ptr.next;
            }
            return new javafx.beans.property.SimpleStringProperty(sb.toString());
        });


        TableColumn<Conditions, String> meds = new TableColumn<>("Rec. Medications");
        meds.setCellValueFactory(c -> {
            StringBuilder sb = new StringBuilder();

            // loop through recommended meds, time complexity o(m)
            Node<String> ptr = c.getValue().getRecMedications().getHead();
            while (ptr != null) {
                sb.append(ptr.data);
                if (ptr.next != null) sb.append(", ");
                ptr = ptr.next;
            }
            return new javafx.beans.property.SimpleStringProperty(sb.toString());
        });

        conditionTable.getColumns().addAll(name, treats, meds);
    }

    private void setupSymptomTable() {

        TableColumn<Symptoms, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getDescription()));

        TableColumn<Symptoms, String> dateCol = new TableColumn<>("Date Recorded");
        dateCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getDaterecorded()));

        symptomTable.getColumns().addAll(descCol, dateCol);
    }

    // this method applies sorting to all patients' treatment lists
// and then refreshes the treatment table
    private void applyTreatmentSort() {

        String choice;

        if (treatmentSortBox == null || treatmentSortBox.getValue() == null) {
            choice = "none";
        } else {
            choice = treatmentSortBox.getValue();
        }


        // go through all patients and sort their treatment lists
        Node<Patients> p = patientManager.getPatients().getHead();

        while (p != null) {
            if (choice.equals("type")) {
                tmManager.sortTreatmentsByType(p.data.getTreatments());
            } else if (choice.equals("date")) {
                tmManager.sortTreatmentsByDate(p.data.getTreatments());
            }
            p = p.next;
        }

        // rebuild table items from the (now sorted) lists
        refreshTreatments();
    }

    // create treatment table columns
    private void setupTreatmentTable() {
        TableColumn<Treatment, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());

        TableColumn<Treatment, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(c -> c.getValue().typeProperty());

        TableColumn<Treatment, String> start = new TableColumn<>("Start");
        start.setCellValueFactory(c -> c.getValue().startDateProperty());

        TableColumn<Treatment, String> end = new TableColumn<>("End");
        end.setCellValueFactory(c -> c.getValue().endDateProperty());

        treatmentTable.getColumns().addAll(id, type, start, end);
    }

    // create medication table columns
    private void setupMedicationTable() {
        TableColumn<Medication, String> id = new TableColumn<>("Med ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());

        TableColumn<Medication, String> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> c.getValue().nameProperty());

        TableColumn<Medication, String> dose = new TableColumn<>("Dosage");
        dose.setCellValueFactory(c -> c.getValue().dosageProperty());

        TableColumn<Medication, String> freq = new TableColumn<>("Frequency");
        freq.setCellValueFactory(c -> c.getValue().frequencyProperty());

        medicationTable.getColumns().addAll(id, name, dose, freq);
    }

    // refresh patient list and move view pointer to index 0
    private void refreshPatients() {
        currentIndex = 0;
        updateCurrentPatientView();
    }

    private void refreshTreatments() {
        treatmentCount = countTreatments();
        currentTreatmentIndex = 0;
        updateCurrentTreatmentView();
    }


    private void refreshMedications() {
        medicationCount = countMedications();
        currentMedicationIndex = 0;
        updateCurrentMedicationView();
    }


    private void refreshSymptoms() {
        symptomCount = countSymptoms();
        currentSymptomIndex = 0;
        updateCurrentSymptomView();
    }

    // count all treatments for all patients
    private int countTreatments() {
        int count = 0;
        Node<Treatment> g = tmManager.getGlobalTreatments().getHead();
        while (g != null) {
            count++;
            g = g.next;
        }
        Node<Patients> p = patientManager.getPatients().getHead();
        while (p != null) {
            Node<Treatment> t = p.data.getTreatments().getHead();
            while (t != null) {
                count++;
                t = t.next;
            }
            p = p.next;
        }
        return count;
    }

    // count all medications for all patients
    private int countMedications() {
        int count = 0;
        Node<Medication> g = tmManager.getGlobalMedications().getHead();
        while (g != null) {
            count++;
            g = g.next;
        }
        Node<Patients> p = patientManager.getPatients().getHead();
        while (p != null) {
            Node<Medication> m = p.data.getMedications().getHead();
            while (m != null) {
                count++;
                m = m.next;
            }
            p = p.next;
        }
        return count;
    }

    // count all symptoms for all patients
    private int countSymptoms() {
        int count = 0;
        Node<Patients> p = patientManager.getPatients().getHead();
        while (p != null) {
            Node<Symptoms> s = p.data.getSymptoms().getHead();
            while (s != null) {
                count++;
                s = s.next;
            }
            p = p.next;
        }
        return count;
    }
    private void updateCurrentTreatmentView() {
        ObservableList<Treatment> list = FXCollections.observableArrayList();

        int i = 0;
        Node<Treatment> g = tmManager.getGlobalTreatments().getHead();
        while (g != null) {
            if (i == currentTreatmentIndex) {
                list.add(g.data);
                treatmentTable.setItems(list);
                return;
            }
            i++;
            g = g.next;
        }
        Node<Patients> p = patientManager.getPatients().getHead();

        while (p != null) {
            Node<Treatment> t = p.data.getTreatments().getHead();
            while (t != null) {
                if (i == currentTreatmentIndex) {
                    list.add(t.data);
                    treatmentTable.setItems(list);
                    return;
                }
                i++;
                t = t.next;
            }
            p = p.next;
        }

        // if no treatments
        treatmentTable.setItems(list);
    }
    private void updateCurrentMedicationView() {
        ObservableList<Medication> list = FXCollections.observableArrayList();

        int i = 0;
        Node<Medication> g = tmManager.getGlobalMedications().getHead();
        while (g != null) {
            if (i == currentMedicationIndex) {
                list.add(g.data);
                medicationTable.setItems(list);
                return;
            }
            i++;
            g = g.next;
        }
        Node<Patients> p = patientManager.getPatients().getHead();

        while (p != null) {
            Node<Medication> m = p.data.getMedications().getHead();
            while (m != null) {
                if (i == currentMedicationIndex) {
                    list.add(m.data);
                    medicationTable.setItems(list);
                    return;
                }
                i++;
                m = m.next;
            }
            p = p.next;
        }

        medicationTable.setItems(list);
    }
    private void updateCurrentSymptomView() {
        ObservableList<Symptoms> list = FXCollections.observableArrayList();

        int i = 0;
        Node<Patients> p = patientManager.getPatients().getHead();

        while (p != null) {
            Node<Symptoms> s = p.data.getSymptoms().getHead();
            while (s != null) {
                if (i == currentSymptomIndex) {
                    list.add(s.data);
                    symptomTable.setItems(list);
                    return;
                }
                i++;
                s = s.next;
            }
            p = p.next;
        }

        symptomTable.setItems(list);
    }
    public static void main(String[] args) {
        launch();
    }
}
