import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class TuitionApp extends Application{
    private final TuitionService service = new TuitionService();
    private final ObservableList<Student> data = FXCollections.observableArrayList();
    private final TableView<Student> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField majorField = new TextField();
    private final TextField creditField = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField searchField = new TextField();

    public static void main(String[] args){
        launch(args);
    }

    @Override
    public void start(Stage stage){
        FilteredList<Student> filtered = new FilteredList<>(data, s -> true);
        searchField.setPromptText("Search by ID or name...");
        searchField.textProperty().addListener((obs, old, text) -> {
            String key = text == null ? "" : text.trim().toLowerCase();
            filtered.setPredicate(s -> key.isEmpty()
                    || s.getStudentId().toLowerCase().contains(key)
                    || s.getFullName().toLowerCase().contains(key));
        });
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("Student ID", s -> s.getStudentId()));
        table.getColumns().add(column("Name", s -> s.getFullName()));
        table.getColumns().add(column("Major", s -> s.getMajor()));
        table.getColumns().add(column("Credit", s -> String.valueOf(s.getCredit())));
        table.getColumns().add(column("Type", s -> typeOf(s)));
        table.getColumns().add(column("Tuition", s -> String.format("%,.0f", s.calculateTuition())));
        table.getColumns().add(column("Status", s -> s.isPaid() ? "PAID" : "UNPAID"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> {
            if (s != null){
                idField.setText(s.getStudentId());
                nameField.setText(s.getFullName());
                majorField.setText(s.getMajor());
                creditField.setText(String.valueOf(s.getCredit()));
                typeBox.setValue(typeOf(s));
            }
        });

        typeBox.getItems().addAll("Regular", "Policy");
        typeBox.setValue("Regular");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Student ID:"), idField);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Major:"), majorField);
        form.addRow(3, new Label("Credits:"), creditField);
        form.addRow(4, new Label("Type:"), typeBox);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button payBtn = new Button("Pay");
        Button invoiceBtn = new Button("Invoice + QR");
        Button clearBtn = new Button("Clear");
        for (Button b : new Button[]{addBtn, updateBtn, deleteBtn, payBtn, invoiceBtn, clearBtn})
            b.setMaxWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> run(this::addStudent));
        updateBtn.setOnAction(e -> run(this::updateStudent));
        deleteBtn.setOnAction(e -> run(this::deleteStudent));
        payBtn.setOnAction(e -> run(this::pay));
        invoiceBtn.setOnAction(e -> run(this::showInvoice));
        clearBtn.setOnAction(e -> clearForm());

        VBox right = new VBox(10, new Label("Student information"), form,
                addBtn, updateBtn, deleteBtn, payBtn, invoiceBtn, clearBtn);
        right.setPadding(new Insets(10));
        right.setPrefWidth(260);

        VBox left = new VBox(10, searchField, table);
        left.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setCenter(left);
        root.setRight(right);

        refresh();
        stage.setTitle("Tuition management system");
        stage.setScene(new Scene(root, 1000, 560));
        stage.show();
    }

    private void addStudent(){
        Student s = "Policy".equals(typeBox.getValue())
                ? new PolicyStudent(idField.getText().trim(), nameField.getText(), majorField.getText(), readCredit())
                : new RegularStudent(idField.getText().trim(), nameField.getText(), majorField.getText(), readCredit());
        service.addStudent(s);
        refresh();
        clearForm();
        info("Student added!");
    }

    private void updateStudent(){
        service.updateStudent(idField.getText().trim(), nameField.getText(), majorField.getText(), readCredit());
        refresh();
        info("Updated!");
    }

    private void deleteStudent(){
        Student s = service.getStudentById(idField.getText().trim());
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + s.getFullName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES){
            service.deleteStudent(s.getStudentId());
            refresh();
            clearForm();
        }
    }

    private void pay(){
        service.payTuition(idField.getText().trim());
        refresh();
        info("PAID!");
    }

    private void showInvoice(){
        TuitionInvoice inv = service.createInvoice(idField.getText().trim());
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Invoice");
        Label text = new Label(inv.toString());
        text.setStyle("-fx-font-family: monospace;");
        ImageView qr = new ImageView(makeQr(inv.getQrContent(), 220));
        VBox box = new VBox(12, text, qr);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private int readCredit(){
        try{
            return Integer.parseInt(creditField.getText().trim());
        } catch (NumberFormatException e){
            throw new TuitionException("Credits must be a number!");
        }
    }

    private void refresh(){
        data.setAll(service.getAllStudents());
    }

    private void clearForm(){
        table.getSelectionModel().clearSelection();
        idField.clear();
        nameField.clear();
        majorField.clear();
        creditField.clear();
        typeBox.setValue("Regular");
    }

    private void run(Runnable action){
        try{
            action.run();
        } catch (RuntimeException e){
            Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage());
            a.setHeaderText(null);
            a.showAndWait();
        }
    }

    private void info(String msg){
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private static String typeOf(Student s){
        return s instanceof PolicyStudent ? "Policy" : "Regular";
    }

    private static TableColumn<Student, String> column(String title, java.util.function.Function<Student, String> getter){
        TableColumn<Student, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        return col;
    }

    private static WritableImage makeQr(String content, int size){
        try{
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size);
            WritableImage img = new WritableImage(size, size);
            PixelWriter pw = img.getPixelWriter();
            for (int x = 0; x < size; x++)
                for (int y = 0; y < size; y++)
                    pw.setColor(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            return img;
        } catch (WriterException e){
            throw new TuitionException("Can't create QR code!");
        }
    }
}
