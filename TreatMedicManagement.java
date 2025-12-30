import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TreatMedicManagement {

    // this list keeps treatments that are not linked to any patient
    private DoubleLinkedList<Treatment> globalTreatments = new DoubleLinkedList<>();

    // this list keeps medications that are not linked to any patient
    private DoubleLinkedList<Medication> globalMedications = new DoubleLinkedList<>();

    // optional reference (not used now, but you can use it later if needed)
    private PatientManager patientManager;

    public TreatMedicManagement() {
    }

    // --- global getters ---

    public DoubleLinkedList<Treatment> getGlobalTreatments() {
        return globalTreatments;
    }

    public DoubleLinkedList<Medication> getGlobalMedications() {
        return globalMedications;
    }

    // --- add to patient / global ---

    // add a treatment to a specific patient
    public void addTreatment(PatientManager m, Patients p, Treatment t) {
        if (p != null && t != null) {
            p.getTreatments().addLast(t);
        }
    }

    // add a treatment to the global list (no patient)
    public void addGlobalTreatment(Treatment t) {
        if (t != null) {
            globalTreatments.addLast(t);
        }
    }

    // add a medication to a specific patient
    public void addMedication(Patients p, Medication m) {
        if (p != null && m != null) {
            p.getMedications().addLast(m);
        }
    }

    // add a medication to the global list (no patient)
    public void addGlobalMedication(Medication m) {
        if (m != null) {
            globalMedications.addLast(m);
        }
    }

    // --- loading from files (comma separated) ---

    // format: tid,patientID,type,start,end
    public void loadTreatments(String filename, PatientManager pm) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length < 5) continue;

            String tid = parts[0].trim();
            int patientID = Integer.parseInt(parts[1].trim());
            String type = parts[2].trim();
            String start = parts[3].trim();
            String end = parts[4].trim();

            Treatment t = new Treatment(tid, type, start, end);
            Patients p = pm.searchById(patientID);

            if (p != null) {
                // attach to this patient
                p.getTreatments().addLast(t);
            } else {
                // patient not found → store as global treatment
                globalTreatments.addLast(t);
            }
        }
        br.close();
    }

    // format: medID,patientID,name,dosage,frequency
    public void loadMedications(String filename, PatientManager pm) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length < 5) continue;

            String medID = parts[0].trim();
            int patientID = Integer.parseInt(parts[1].trim());
            String name = parts[2].trim();
            String dosage = parts[3].trim();
            String frequency = parts[4].trim();

            Patients p = pm.searchById(patientID);
            Medication m = new Medication(medID, name, dosage, frequency);

            if (p != null) {
                // attach to this patient
                p.getMedications().addLast(m);
            } else {
                // patient not found → store as global medication
                globalMedications.addLast(m);
            }
        }
        br.close();
    }

    // --- search / delete inside patient lists ---

    public Treatment searchTreatment(Patients p, String id) {
        if (p == null || id == null) return null;

        Node<Treatment> ptr = p.getTreatments().getHead();
        while (ptr != null) {
            if (ptr.data.getId().equals(id))
                return ptr.data;
            ptr = ptr.next;
        }
        return null;
    }

    public void deleteTreatment(Patients p, String id) {
        if (p == null || id == null) return;

        Treatment t = searchTreatment(p, id);
        if (t != null)
            p.getTreatments().remove(t);
    }

    public Medication searchMedication(Patients p, String id) {
        if (p == null || id == null) return null;

        Node<Medication> ptr = p.getMedications().getHead();
        while (ptr != null) {
            if (ptr.data.getId().equals(id))
                return ptr.data;
            ptr = ptr.next;
        }
        return null;
    }

    public void deleteMedication(Patients p, String id) {
        if (p == null || id == null) return;

        Medication m = searchMedication(p, id);
        if (m != null)
            p.getMedications().remove(m);
    }

    // --- delete from global lists ---

    public void deleteGlobalTreatment(String tid) {
        if (tid == null) return;

        Node<Treatment> ptr = globalTreatments.getHead();
        while (ptr != null) {
            if (ptr.data.getId().equalsIgnoreCase(tid)) {
                globalTreatments.remove(ptr.data);
                return;
            }
            ptr = ptr.next;
        }
    }

    public void deleteGlobalMedication(String mid) {
        if (mid == null) return;

        Node<Medication> ptr = globalMedications.getHead();
        while (ptr != null) {
            if (ptr.data.getId().equalsIgnoreCase(mid)) {
                globalMedications.remove(ptr.data);
                return;
            }
            ptr = ptr.next;
        }
    }

    // --- sorting methods (your bubble sort) ---

    public void sortTreatmentsByType(DoubleLinkedList<Treatment> list) {
        if (list == null || list.getHead() == null) return;

        // Step 1: copy to observable list
        ObservableList<Treatment> temp = FXCollections.observableArrayList();
        Node<Treatment> ptr = list.getHead();
        while (ptr != null) {
            temp.add(ptr.data);
            ptr = ptr.next;
        }

        FXCollections.sort(temp, (a, b) ->
                a.getType().compareToIgnoreCase(b.getType())
        );

        ptr = list.getHead();
        int index = 0;
        while (ptr != null) {
            ptr.data = temp.get(index++);
            ptr = ptr.next;
        }
    }

    public void sortTreatmentsByDate(DoubleLinkedList<Treatment> list) {
        if (list == null || list.getHead() == null) return;

        ObservableList<Treatment> temp = FXCollections.observableArrayList();
        Node<Treatment> ptr = list.getHead();
        while (ptr != null) {
            temp.add(ptr.data);
            ptr = ptr.next;
        }

        FXCollections.sort(temp, (a, b) ->
                a.getStartDate().compareToIgnoreCase(b.getStartDate())
        );

        ptr = list.getHead();
        int index = 0;
        while (ptr != null) {
            ptr.data = temp.get(index++);
            ptr = ptr.next;
        }
    }
}

    class MedicationAdherenceReport {

        private PatientManager pm;
        TreatMedicManagement tm = new TreatMedicManagement();
        private ComboBox<String> sortBox;
        private TextArea area;

        public MedicationAdherenceReport(PatientManager pm) {
            this.pm = pm;
        }


        public void show() {
            Stage stage = new Stage();
            stage.setTitle("Medication Adherence Report");

            Label title = new Label("medication adherence report");

            // ComboBox inside the report window
            Label sortLabel = new Label("sort medications by: ");
            sortBox = new ComboBox<>();
            sortBox.getItems().addAll("none", "name");
            sortBox.setValue("none");

            HBox sortRow = new HBox(10, sortLabel, sortBox);

            area = new TextArea();
            area.setEditable(false);
            area.setWrapText(true);

            sortBox.setOnAction(e -> buildReportText());

            buildReportText();

            VBox root = new VBox(10, title, sortRow, area);
            root.setPadding(new Insets(15));

            Scene scene = new Scene(root, 900, 500);
            stage.setScene(scene);
            stage.show();
        }


        private void buildReportText() {

            String choice = sortBox.getValue();

            // Apply sorting medication lists for each patient
            if (choice.equals("name")) {
                Node<Patients> ptr = pm.getPatients().getHead();

                while (ptr != null) {
                    sortMedicationsByName(ptr.data.getMedications());
                    ptr = ptr.next;
                }
            }

            // Build text report
            StringBuilder sb = new StringBuilder();

            Node<Patients> p = pm.getPatients().getHead();
            while (p != null) {
                Patients pat = p.data;

                Node<Medication> m = pat.getMedications().getHead();
                if (m == null) {
                    p = p.next;
                    continue;
                }

                sb.append("Patient: ").append(pat.getName())
                        .append("  |  ID: ").append(pat.getId())
                        .append("  |  Condition: ").append(pat.getCondition())
                        .append("\n");

                sb.append("  Medications:\n");
                while (m != null) {
                    sb.append("    - [").append(m.data.getId()).append("] ")
                            .append(m.data.getName())
                            .append(" | Dosage: ").append(m.data.getDosage())
                            .append(" | Frequency: ").append(m.data.getFrequency())
                            .append("\n");

                    m = m.next;
                }

                sb.append("\n");
                p = p.next;
            }

            area.setText(sb.toString());
        }

        public void sortMedicationsByName(DoubleLinkedList<Medication> list) {
            if (list == null || list.getHead() == null) return;

            ObservableList<Medication> temp = FXCollections.observableArrayList();
            Node<Medication> ptr = list.getHead();
            while (ptr != null) {
                temp.add(ptr.data);
                ptr = ptr.next;
            }

            FXCollections.sort(temp, (a, b) -> a.getName().compareToIgnoreCase(b.getName())
            );

            ptr = list.getHead();
            int index = 0;
            while (ptr != null) {
                ptr.data = temp.get(index++);
                ptr = ptr.next;
            }
        }
    }
