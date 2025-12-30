import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SymptomHistoryReport {

    // this keeps a reference to all patients
    private PatientManager pm;

    // constructor gets the patient manager
    public SymptomHistoryReport(PatientManager pm) {
        this.pm = pm;
    }

    // this method builds the text and shows the report window
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Symptom History Report");

        // text area to show all symptoms
        TextArea area = new TextArea();
        area.setEditable(false);       // user cannot change text
        area.setWrapText(true);        // wrap long lines

        // build the report text
        StringBuilder sb = new StringBuilder();

        // go through all patients
        Node<Patients> p = pm.getPatients().getHead();
        while (p != null) {
            Patients pat = p.data;

            String patientName = pat.getName();
            String condition = pat.getCondition();

            // get all symptoms for this patient
            Node<Symptoms> s = pat.getSymptoms().getHead();

            // if no symptoms, skip this patient
            if (s == null) {
                p = p.next;
                continue;
            }

            // add a small header for each patient
            sb.append("patient: ").append(patientName)
                    .append("  |  condition: ").append(condition)
                    .append("\n");

            // list each symptom
            while (s != null) {
                Symptoms sym = s.data;
                sb.append("  - ")
                        .append(sym.getDescription())
                        .append("  (date: ")
                        .append(sym.getDaterecorded())
                        .append(")\n");
                s = s.next;
            }

            sb.append("\n"); // empty line between patients
            p = p.next;
        }

        // put the text into the text area
        if (sb.length() == 0) {
            area.setText("no symptoms found in the system.");
        } else {
            area.setText(sb.toString());
        }

        Label title = new Label("symptom history report");
        VBox root = new VBox(10, title, area);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.show();
    }
}
