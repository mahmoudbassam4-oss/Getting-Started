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

public class ConditionManagement extends Conditions {

    private DoubleLinkedList<Conditions> list;

    // constructor with no parameters (empty object, list must be set later)
    public ConditionManagement() {

    }

    // constructor that takes a linked list of conditions and saves it
    public ConditionManagement(DoubleLinkedList<Conditions> list) {
        this.list = list;
    }

    // return the linked list that has all conditions
    // time complexity: o(1)
    public DoubleLinkedList<Conditions> getConditions() {
        return list;

    }

    // add a new condition with a given name to the end of the list
    // time complexity: o(1)
    public void addCondition(String name) {
        list.addLast(new Conditions(name));
    }

    // search in the list for a condition by name
    // it goes from the head to the end and compares names
    // time complexity: o(n) where n is number of conditions
    public Conditions searchCondition(String name) {
        Node<Conditions> ptr = list.getHead();
        while (ptr != null) {
            if (ptr.data.getName().equalsIgnoreCase(name)) {
                return ptr.data;
            }
            ptr = ptr.next;
        }
        return null;
    }

    // update the name and description of a condition
    // first it searches by old name, then changes fields
    // time complexity: o(n) because it uses searchcondition
    public void updateCondition(String oldName, String newName, String newDesc) {
        Conditions c = searchCondition(oldName);
        if (c != null) {
            c.setName(newName);
            c.setDescription(newDesc);
        }
    }

    // delete a condition by name from the list
    // it moves through the list and removes the matching one
    // time complexity: o(n)
    public void deleteCondition(String name) {
        Node<Conditions> ptr = list.getHead();
        while (ptr != null) {
            if (ptr.data.getName().equalsIgnoreCase(name)) {
                list.remove(ptr.data);
                return;
            }
            ptr = ptr.next;
        }
    }

    // load conditions from a text file each line has data separated by |
    // it reads line by line and adds conditions to the list
    // time complexity: o(n)  n is the number of lines in the file
    public void loadConditions(String filename) throws java.io.IOException {
        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] p = line.split("\\|");
            if (p.length < 2) continue;

            String name = p[0].trim();
            String desc = p[1].trim();

            addCondition(name);
        }
        br.close();
    }
}

class AddConditionButton {

    private final Stage stage;
    private final ConditionManagement conditionManager;

    // constructor takes the condition manager so we can add new conditions to it
    public AddConditionButton(ConditionManagement cm) {
        this.conditionManager = cm;
        stage = new Stage();
        stage.setTitle("Add Condition");

        BorderPane root = new BorderPane();


        Label title = new Label("Add Condition");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.DARKBLUE);
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setVgap(15);
        form.setHgap(10);

        TextField nameField = new TextField();
        Label message = new Label();

        form.add(new Label("Condition Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(message, 0, 1, 2, 1);

        root.setCenter(form);

        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER);

        Button add = new Button("Add");
        Button cancel = new Button("Cancel");

        box.getChildren().addAll(add, cancel);
        root.setBottom(box);

        // time complexity: o(1) because it only does simple checks and addcondition
        add.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                message.setText("Enter condition name.");
                return;
            }

            conditionManager.addCondition(name);

            message.setText("Condition added.");
            nameField.clear();
        });

        cancel.setOnAction(e -> stage.close());

        stage.setScene(new Scene(root, 400, 230));
    }

    public void show() {
        stage.show();
    }
}
