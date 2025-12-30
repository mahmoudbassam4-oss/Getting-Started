import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class DoubleLinkedList<T> {
    Node<T> head;
    Node<T> tail;
    int length;

    public final T getFirst() {
        if (isEmpty()) {
            return null;
        }
        return head.data;
    }

    public Node<T> getHead() {
        return head;
    }

    public void setHead(Node<T> head) {
        this.head = head;
    }

    public Node<T> getTail() {
        return tail;
    }

    public void setTail(Node<T> tail) {
        this.tail = tail;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public final T getLast() {
        if (isEmpty()) {
            return null;
        }
        return tail.data;
    }

    public final boolean isEmpty() {
        return length == 0;
    }

    public void addFirst(T data) {
        Node<T> newNode = new Node<>(data);

        if (isEmpty()) {
            head = tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        length++;
    }

    public void addLast(T data) {
        Node<T> newNode = new Node<>(data);

        if (isEmpty()) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        length++;
    }

    public final void add(T data, int index) {
        if (index < 0 || index > length) {
            throw new IllegalArgumentException("Index out of bounds");
        }

        Node<T> newNode = new Node<>(data);

        if (index == 0) {
            if (isEmpty()) {
                head = tail = newNode;
            } else {
                newNode.next = head;
                head.prev = newNode;
                head = newNode;
            }
        } else if (index == length) {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        } else {
            Node<T> ptr = head;
            for (int i = 0; i < index; i++) {
                ptr = ptr.next;
            }
            Node<T> previous = ptr.prev;

            previous.next = newNode;
            newNode.prev = previous;

            newNode.next = ptr;
            ptr.prev = newNode;
        }

        length++;
    }


    public final boolean removeFirst() {
        if (isEmpty()) {
            return false;
        } else if (length == 1) {
            head = tail = null;
        } else {
            Node<T> temp = head;
            head = head.next;
            head.prev = null;
            temp.next = null;
        }
        length--;
        return true;
    }

    public final boolean removeLast() {
        if (isEmpty()) {
            return false;
        } else if (length == 1) {
            head = tail = null;
        } else {
            Node<T> temp = tail;
            tail = tail.prev;
            tail.next = null;
            temp.prev = null;
        }
        length--;
        return true;
    }

    public final boolean remove(int index) {
        if (index < 0 || index >= length) {
            throw new IllegalArgumentException("index out of bounds");
        }

        if (index == 0) {
            return removeFirst();
        } else if (index == length - 1) {
            return removeLast();
        } else {
            Node<T> ptr = head;
            for (int i = 0; i < index; i++) {
                ptr = ptr.next;
            }

            ptr.prev.next = ptr.next;
            ptr.next.prev = ptr.prev;

            ptr.next = null;
            ptr.prev = null;

            length--;
            return true;
        }
    }


    public final boolean remove(T data) {
        if (isEmpty()) {
            return false;
        }

        Node<T> ptr = head;
        int index = 0;

        while (ptr != null) {
            if (ptr.data.equals(data)) {
                remove(index);
                return true;
            }
            ptr = ptr.next;
            index++;
        }
        return false;
    }

    public String toString() {
        String s = "{";
        if (isEmpty()) {
            s += "}";
        } else {
            Node<T> ptr = head;
            while (ptr != null) {
                s += ptr.toString();
                ptr = ptr.next;
            }
        }
        return s;
    }
}

   class Patients implements Comparable<Patients> {
        private IntegerProperty id;
        private StringProperty name;
        private IntegerProperty age;
        private StringProperty condition;

        private DoubleLinkedList<Treatment> treatments;
        private DoubleLinkedList<Medication> medications;
        private DoubleLinkedList<Symptoms> symptoms;

        public Patients() {

        }
        public Patients(int id, String name, int age, String condition) {
            this.id = new SimpleIntegerProperty(id);
            this.name = new SimpleStringProperty(name);
            this.age = new SimpleIntegerProperty(age);
            this.condition = new SimpleStringProperty(condition);
            this.treatments = new DoubleLinkedList<>();
            this.medications = new DoubleLinkedList<>();
            this.symptoms = new DoubleLinkedList<>();
        }

        public int getId() {
            return id.get();
        }

        public String getName() {
            return name.get();
        }

        public int getAge() {
            return age.get();
        }

        public String getCondition() {
            return condition.get();
        }

        public void setId(int id) {
            this.id.set(id);
        }

        public void setName(String name) {
            this.name.set(name);
        }

        public void setAge(int age) {
            this.age.set(age);
        }

        public void setCondition(String condition) {
            this.condition.set(condition);
        }

        public IntegerProperty idProperty() {
            return id;
        }

        public StringProperty nameProperty() {
            return name;
        }

        public IntegerProperty ageProperty() {
            return age;
        }

        public StringProperty conditionProperty() {
            return condition;
        }

        public DoubleLinkedList<Treatment> getTreatments() {
            if (treatments == null)
                treatments = new DoubleLinkedList<>();
            return treatments;
        }

        public DoubleLinkedList<Medication> getMedications() {
            if (medications == null) medications = new DoubleLinkedList<>();
            return medications;
        }

        public DoubleLinkedList<Symptoms> getSymptoms() {
            if (symptoms == null) symptoms = new DoubleLinkedList<>();
            return symptoms;
        }

        public void setTreatments(DoubleLinkedList<Treatment> t) {
            this.treatments = t;
        }

        public void setMedications(DoubleLinkedList<Medication> m) {
            this.medications = m;
        }

        public void setSymptoms(DoubleLinkedList<Symptoms> s) {
            this.symptoms = s;
        }

        @Override
        public int compareTo(Patients o) {
            return this.getName().compareToIgnoreCase(o.getName());
        }
    }


class Medication implements Comparable<Medication> {
    private StringProperty id;
    private StringProperty name;
    private StringProperty dosage;
    private StringProperty frequency;

    public Medication(String id, String name, String dosage, String frequency) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.dosage = new SimpleStringProperty(dosage);
        this.frequency = new SimpleStringProperty(frequency);
    }

    public String getId() {
        return id.get();
    }

    public String getName() {
        return name.get();
    }

    public String getDosage() {
        return dosage.get();
    }

    public String getFrequency() {
        return frequency.get();
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public void setDosage(String dosage) {
        this.dosage.set(dosage);
    }

    public void setFrequency(String frequency) {
        this.frequency.set(frequency);
    }

    public StringProperty idProperty() {
        return id;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public StringProperty dosageProperty() {
        return dosage;
    }

    public StringProperty frequencyProperty() {
        return frequency;
    }

    @Override
    public int compareTo(Medication o) {
        return this.getName().compareToIgnoreCase(o.getName());
    }
}

class Treatment implements Comparable<Treatment> {
    private StringProperty id;
    private StringProperty type;
    private StringProperty startDate;
    private StringProperty endDate;

    public Treatment(String id, String type, String startDate, String endDate) {
        this.id = new SimpleStringProperty(id);
        this.type = new SimpleStringProperty(type);
        this.startDate = new SimpleStringProperty(startDate);
        this.endDate = new SimpleStringProperty(endDate);
    }

    public String getId() {
        return id.get();
    }

    public String getType() {
        return type.get();
    }

    public String getStartDate() {
        return startDate.get();
    }

    public String getEndDate() {
        return endDate.get();
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public void setType(String type) {
        this.type.set(type);
    }

    public void setStartDate(String startDate) {
        this.startDate.set(startDate);
    }

    public void setEndDate(String endDate) {
        this.endDate.set(endDate);
    }

    public StringProperty idProperty() {
        return id;
    }

    public StringProperty typeProperty() {
        return type;
    }

    public StringProperty startDateProperty() {
        return startDate;
    }

    public StringProperty endDateProperty() {
        return endDate;
    }

    @Override
    public int compareTo(Treatment o) {
        return this.getStartDate().compareTo(o.getStartDate());
    }
}


class Symptoms {

    private StringProperty description;
    private StringProperty daterecorded;
public Symptoms(){

}
    public Symptoms(String description, String daterecorded) {
        this.description = new SimpleStringProperty(description);
        this.daterecorded = new SimpleStringProperty(daterecorded);
    }

    public String getDescription() {
        return description.get();
    }

    public String getDaterecorded() {
        return daterecorded.get();
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public void setDaterecorded(String daterecorded) {
        this.daterecorded.set(daterecorded);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public StringProperty daterecordedProperty() {
        return daterecorded;
    }
}

class Conditions {

    private String name;
    private String description;
    private DoubleLinkedList<String> recTreatments;
    private DoubleLinkedList<String> recMedications;

    public Conditions(){

    }
    public Conditions(String name) {
        this.name = name;
    }
    public Conditions(String name, DoubleLinkedList<String> recTreatments, DoubleLinkedList<String> recMedications) {
        this.name = name;
        this.description = "";
        this.recTreatments = recTreatments;
        this.recMedications = recMedications;
    }

    public Conditions(String name, String description) {
        this.name = name;
        this.description = description;
        this.recTreatments = new DoubleLinkedList<>();
        this.recMedications = new DoubleLinkedList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DoubleLinkedList<String> getRecTreatments() {
        return recTreatments;
    }

    public DoubleLinkedList<String> getRecMedications() {
        return recMedications;
    }
}



