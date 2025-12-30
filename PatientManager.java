import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
public class PatientManager  {

    private DoubleLinkedList<Patients> patients = new DoubleLinkedList<>();

    // this is the manager class that keeps a list of patients
    public PatientManager() {
    }

    // returns the linked list that stores all patients
    // time complexity: o(1)
    public DoubleLinkedList<Patients> getPatients() {
        return patients;
    }

    // creates a new patient and adds it to the end of the list
    // time complexity: o(1) if addlast is o(1) in the double linked list
    public void addPatient(int id, String name, int age, String condition) {
        Patients p = new Patients(id, name, age, condition);
        getPatients().addLast(p);
    }

    // searches for a patient by id by going through the list from head to tail
    // time complexity: o(n) where n is number of patients
    public Patients searchById(int id) {
        Node<Patients> ptr = getPatients().getHead();
        while (ptr != null) {
            if (ptr.data.getId() == id)
                return ptr.data;
            ptr = ptr.next;
        }
        return null;
    }

    // deletes a patient with the given id if found
    // time complexity: o(n) because it calls searchbyid and then remove inside the list
    public boolean deletePatient(int id) {
        Patients p = searchById(id);
        if (p != null) {
            return getPatients().remove(p);
        }
        return false;
    }

    // reads patients from a file and adds them to the list
    // each line is: id,name,age,condition
    // time complexity: o(m) where m is number of lines in the file
    public void loadPatients(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");
            if (parts.length < 4) continue;
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            int age = Integer.parseInt(parts[2].trim());
            String cond = parts[3].trim();
            addPatient(id, name, age, cond);
        }
        br.close();
    }
}

class AddPatientButton {

    private final Stage stage;
    private final PatientManager patientManager;

    public AddPatientButton(PatientManager pm) {
        this.patientManager = pm;

        stage = new Stage();
        stage.setTitle("Add Patient");

        BorderPane root = new BorderPane();

        // title text at the top
        Label titleLabel = new Label("Add Patient");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.DARKBLUE);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setTop(titleLabel);

        // form grid for the input fields
        GridPane form = new GridPane();
        form.setVgap(15);
        form.setHgap(10);
        form.setPadding(new Insets(20));

        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField conditionField = new TextField();
        Label message = new Label();

        form.add(new Label("Patient ID:"), 0, 0);
        form.add(idField, 1, 0);

        form.add(new Label("Name:"), 0, 1);
        form.add(nameField, 1, 1);

        form.add(new Label("Age:"), 0, 2);
        form.add(ageField, 1, 2);

        form.add(new Label("Condition:"), 0, 3);
        form.add(conditionField, 1, 3);

        form.add(message, 0, 4, 2, 1);

        root.setCenter(form);

        // buttons at the bottom to add or cancel
        HBox btnBox = new HBox(20);
        btnBox.setAlignment(Pos.CENTER);
        Button addBtn = new Button("Add");
        Button cancelBtn = new Button("Cancel");
        btnBox.getChildren().addAll(addBtn, cancelBtn);

        root.setBottom(btnBox);

        // when user clicks add button
        // time complexity: o(1) for this handler plus o(1) for addpatient
        addBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String condition = conditionField.getText().trim();

                // check that required fields are not empty
                if (name.isEmpty() || condition.isEmpty()) {
                    message.setText("All fields must be filled.");
                    return;
                }

                // add new patient to the list
                patientManager.addPatient(id, name, age, condition);

                message.setText("Patient added successfully!");

                // clear text fields after adding
                idField.clear();
                nameField.clear();
                ageField.clear();
                conditionField.clear();

            } catch (NumberFormatException ex) {
                // this happens if id or age are not numbers
                message.setText("Invalid number format.");
            }
        });

        // when user clicks cancel, close the window
        cancelBtn.setOnAction(e -> stage.close());

        stage.setScene(new Scene(root, 400, 350));
    }

    // show the add patient window
    public void show() {
        stage.show();
    }
}

class UpdatePatientButton {

    private final Stage stage;
    private final PatientManager pm;

    // this class makes a window to update patient info
    public UpdatePatientButton(PatientManager pm) {
        this.pm = pm;

        stage = new Stage();
        stage.setTitle("Update Patient");

        BorderPane root = new BorderPane();

        // title label at the top
        Label title = new Label("Update Patient");
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // grid for inputs and message
        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setVgap(15);
        form.setHgap(10);

        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField conditionField = new TextField();
        Label message = new Label();

        form.add(new Label("Patient ID:"), 0, 0);
        form.add(idField, 1, 0);

        form.add(new Label("New Name:"), 0, 1);
        form.add(nameField, 1, 1);

        form.add(new Label("New Age:"), 0, 2);
        form.add(ageField, 1, 2);

        form.add(new Label("New Condition:"), 0, 3);
        form.add(conditionField, 1, 3);

        form.add(message, 0, 4, 2, 1);

        root.setCenter(form);

        // buttons to update or cancel
        HBox btnBox = new HBox(20);
        btnBox.setAlignment(Pos.CENTER);

        Button updateBtn = new Button("Update");
        Button cancelBtn = new Button("Cancel");

        btnBox.getChildren().addAll(updateBtn, cancelBtn);
        root.setBottom(btnBox);

        // when user clicks update
        // time complexity: o(n) because it uses searchbyid
        updateBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                Patients p = pm.searchById(id);

                // if patient not found show message
                if (p == null) {
                    message.setText("Patient not found.");
                    return;
                }

                String newName = nameField.getText().trim();
                String newCondition = conditionField.getText().trim();
                int newAge = Integer.parseInt(ageField.getText().trim());

                // update only if fields not empty
                if (!newName.isEmpty()) p.setName(newName);
                if (!newCondition.isEmpty()) p.setCondition(newCondition);
                p.setAge(newAge);

                message.setText("Patient updated successfully.");

                // clear fields after update
                nameField.clear();
                ageField.clear();
                conditionField.clear();

            } catch (NumberFormatException ex) {
                message.setText("Invalid input.");
            }
        });

        // close the window on cancel
        cancelBtn.setOnAction(e -> stage.close());

        stage.setScene(new Scene(root, 420, 330));
    }

    // show the update patient window
    public void show() {
        stage.show();
    }
}
