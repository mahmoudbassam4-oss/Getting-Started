import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PatientTreatmentReport {

    // we use this to reach all patients and their lists
    private PatientManager pm;

    private ComboBox<String> sortBox;
    private TextArea area;

    // constructor stays with ONE argument
    public PatientTreatmentReport(PatientManager pm) {
        this.pm = pm;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Patient Treatment Report");

        Label title = new Label("patient treatment report");

        // combobox to choose sorting
        Label sortLabel = new Label("sort treatments by: ");
        sortBox = new ComboBox<>();
        sortBox.getItems().addAll("none", "type", "date");
        sortBox.setValue("none");

        HBox sortRow = new HBox(10, sortLabel, sortBox);

        area = new TextArea();
        area.setEditable(false);
        area.setWrapText(true);

        // when user changes sort option, rebuild text
        sortBox.setOnAction(e -> buildReportText());

        // first build once
        buildReportText();

        VBox root = new VBox(10, title, sortRow, area);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 900, 500);
        stage.setScene(scene);
        stage.show();
    }

    // builds the text report and does sorting based on combo choice
    private void buildReportText() {
        String choice = (sortBox == null || sortBox.getValue() == null)
                ? "none"
                : sortBox.getValue();

        // apply sorting on each patient's treatment list
        if (choice.equals("type")) {
            sortAllTreatmentsByType();
        } else if (choice.equals("date")) {
            sortAllTreatmentsByStartDate();
        }
        // if "none" we do not sort and keep current order

        StringBuilder sb = new StringBuilder();

        Node<Patients> p = pm.getPatients().getHead();
        while (p != null) {
            Patients pat = p.data;

            sb.append("patient: ").append(pat.getName())
                    .append("  |  id: ").append(pat.getId())
                    .append("  |  condition: ").append(pat.getCondition())
                    .append("\n");

            // treatments
            Node<Treatment> t = pat.getTreatments().getHead();
            if (t == null) {
                sb.append("  treatments: none\n");
            } else {
                sb.append("  treatments:\n");
                while (t != null) {
                    Treatment tr = t.data;
                    sb.append("    - [").append(tr.getId()).append("] ")
                            .append(tr.getType())
                            .append("  (")
                            .append(tr.getStartDate())
                            .append(" -> ")
                            .append(tr.getEndDate())
                            .append(")\n");
                    t = t.next;
                }
            }

            // medications (not sorted here, just listed)
            Node<Medication> m = pat.getMedications().getHead();
            if (m == null) {
                sb.append("  medications: none\n");
            } else {
                sb.append("  medications:\n");
                while (m != null) {
                    Medication med = m.data;
                    sb.append("    - [").append(med.getId()).append("] ")
                            .append(med.getName())
                            .append("  dosage: ").append(med.getDosage())
                            .append("  freq: ").append(med.getFrequency())
                            .append("\n");
                    m = m.next;
                }
            }

            sb.append("\n");
            p = p.next;
        }

        if (sb.length() == 0) {
            area.setText("no patients or treatments found.");
        } else {
            area.setText(sb.toString());
        }
    }

    // sort each patient's treatments by type (a → z), simple bubble sort
    private void sortAllTreatmentsByType() {
        Node<Patients> p = pm.getPatients().getHead();
        while (p != null) {
            DoubleLinkedList<Treatment> list = p.data.getTreatments();
            SortTreatmentsByType(list);
            p = p.next;
        }
    }

    // sort each patient's treatments by start date string
    // (assumes format like 2025-01-10 so string compare works)
    private void sortAllTreatmentsByStartDate() {
        Node<Patients> p = pm.getPatients().getHead();
        while (p != null) {
            DoubleLinkedList<Treatment> list = p.data.getTreatments();
            SortTreatmentsByStartDate(list);
            p = p.next;
        }
    }

    // bubble sort by type
    private void SortTreatmentsByType(DoubleLinkedList<Treatment> list) {
        if (list == null || list.getHead() == null) return;

        boolean swapped = true;
        while (swapped) {
            swapped = false;
            Node<Treatment> ptr = list.getHead();

            while (ptr != null && ptr.next != null) {
                String a = ptr.data.getType();
                String b = ptr.next.data.getType();

                if (a.compareToIgnoreCase(b) > 0) {
                    Treatment temp = ptr.data;
                    ptr.data = ptr.next.data;
                    ptr.next.data = temp;
                    swapped = true;
                }
                ptr = ptr.next;
            }
        }
    }

    // bubble sort by start date string
    private void SortTreatmentsByStartDate(DoubleLinkedList<Treatment> list) {
        if (list == null || list.getHead() == null)
            return;

        boolean swapped = true;
        while (swapped) {
            swapped = false;
            Node<Treatment> ptr = list.getHead();

            while (ptr != null && ptr.next != null) {
                String a = ptr.data.getStartDate();
                String b = ptr.next.data.getStartDate();

                if (a.compareToIgnoreCase(b) > 0) {
                    Treatment temp = ptr.data;
                    ptr.data = ptr.next.data;
                    ptr.next.data = temp;
                    swapped = true;
                }
                ptr = ptr.next;
            }
        }
    }
}
