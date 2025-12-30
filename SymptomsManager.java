import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class SymptomsManager extends Symptoms{
    private PatientManager patientManager;

    public SymptomsManager(PatientManager pm) {
        this.patientManager = pm;
    }
    public SymptomsManager() {

    }
    public void loadSymptoms(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split("\\|");
            if (parts.length < 3) continue;

            int id = Integer.parseInt(parts[0].trim());
            String desc = parts[1].trim();
            String date = parts[2].trim();

            // find the patient
            Patients p = patientManager.searchById(id);
            if (p != null) {
                // add symptom to this patient
                addSymptom(p, desc, date);
            }
        }

        br.close();
    }

    // add a symptom to a patient object directly
    // time complexity: o(1) if addlast is o(1)
    public void addSymptom(Patients p, String description, String date) {
        Symptoms s = new Symptoms(description, date);
        p.getSymptoms().addLast(s);
    }

    // add a symptom by patient id
    // returns true if added, false if patient not found
    // time complexity: o(n) because of searchbyid
    public boolean addSymptom(int patientId, String description, String date) {
        Patients p = patientManager.searchById(patientId);
        if (p == null) {
            return false;
        }
        addSymptom(p, description, date);
        return true;
    }

    // delete one symptom from a patient using description and date
    // returns true if deleted, false if not found
    // time complexity: o(k) where k is number of symptoms for that patient
    public boolean deleteSymptom(int patientId, String description, String date) {
        Patients p = patientManager.searchById(patientId);
        if (p == null) {
            return false;
        }

        DoubleLinkedList<Symptoms> list = p.getSymptoms();
        Node<Symptoms> ptr = list.getHead();

        while (ptr != null) {
            Symptoms s = ptr.data;
            if (s.getDescription().equalsIgnoreCase(description)
                    && s.getDaterecorded().equalsIgnoreCase(date)) {

                // remove this symptom from the list
                list.remove(s);
                return true;
            }
            ptr = ptr.next;
        }

        return false;
    }

    // get the list of symptoms for one patient by id
    // returns null if patient not found
    // time complexity: o(n) because of searchbyid
    public DoubleLinkedList<Symptoms> getSymptomsForPatient(int patientId) {
        Patients p = patientManager.searchById(patientId);
        if (p == null) {
            return null;
        }
        return p.getSymptoms();
    }

}
