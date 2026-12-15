import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;

/**
 * Academic Performance Optimizer
 * Helps students focus on subjects with low grades by listing their
 * assignments and exams and highlighting the ones that need attention.
 */
public class AcademicPerformanceOptimizer extends Application {
    // Base class for every task; subclasses only define their type
    public static abstract class Task {
        private final String title;
        private final String subject;
        private final double subjectGrade;
        private final LocalDate deadline;

        public Task(String title, String subject, double subjectGrade, LocalDate deadline) {
            this.title = title;
            this.subject = subject;
            this.subjectGrade = subjectGrade;
            this.deadline = deadline;
        }

        public String getTitle() {
            return title;
        }
        public String getSubject() {
            return subject;
        }
        public double getSubjectGrade() {
            return subjectGrade;
        }
        public LocalDate getDeadline() {
            return deadline;
        }

        // Grades below 60 get top priority
        public String getSmartPriority() {
            return (subjectGrade < 60) ? "قصوى (تحتاج تركيز)" : "❤️ احسنت";
        }

        public abstract String getType();
    }

    // Polymorphism: each subclass returns its own type
    public static class AssignmentTask extends Task {
        public AssignmentTask(String t, String s, double g, LocalDate d) {
            super(t, s, g, d);
        }
        @Override
        public String getType() {
            return "واجب";
        }
    }

    public static class ExamTask extends Task {
        public ExamTask(String t, String s, double g, LocalDate d) {
            super(t, s, g, d);
        }
        @Override
        public String getType() {
            return "اختبار";
        }
    }

    // ObservableList updates the table automatically when a task is added
    private final TableView<Task> taskTable = new TableView<>();
    private final ObservableList<Task> taskList = FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
        // --- Table columns (each column reads a getter from Task) ---
        TableColumn<Task, String> colSub = new TableColumn<>("المادة");
        colSub.setCellValueFactory(new PropertyValueFactory<>("subject"));

        TableColumn<Task, LocalDate> colDate = new TableColumn<>("التاريخ");
        colDate.setCellValueFactory(new PropertyValueFactory<>("deadline"));

        TableColumn<Task, String> colType = new TableColumn<>("النوع");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Task, String> colPrio = new TableColumn<>("الأولوية");
        colPrio.setCellValueFactory(new PropertyValueFactory<>("smartPriority"));

        TableColumn<Task, String> colTitle = new TableColumn<>("عنوان");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));

        taskTable.getColumns().addAll(colSub, colDate, colType, colPrio, colTitle);
        taskTable.setItems(taskList);

        taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Highlight rows where the grade is below 60
        taskTable.setRowFactory(tv -> new TableRow<Task>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getSubjectGrade() < 60) {
                    setStyle("-fx-background-color: #FCBDBD;");
                } else {
                    setStyle("");
                }
            }
        });

        // --- Input form ---
        VBox inputSection = new VBox(10);
        inputSection.setPadding(new Insets(15));
        inputSection.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ddd; -fx-border-radius: 5;");

        TextField tfName = new TextField(); tfName.setPromptText("اسم الطالب");
        TextField tfTaskTitle = new TextField(); tfTaskTitle.setPromptText("عنوان ");
        TextField tfSubject = new TextField(); tfSubject.setPromptText("المادة");
        TextField tfGrade = new TextField(); tfGrade.setPromptText("درجة المادة (0-100)");

        ComboBox<String> cbType = new ComboBox<>(FXCollections.observableArrayList("واجب", "اختبار"));
        cbType.setPromptText("نوع المهمة");
        cbType.setMaxWidth(Double.MAX_VALUE);

        DatePicker dpDeadline = new DatePicker(LocalDate.now());
        dpDeadline.setMaxWidth(Double.MAX_VALUE);

        Button btnAdd = new Button("إضافة المهمة وتحليل الأولوية");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");

        inputSection.getChildren().addAll(
            new Label("الأداء الأكاديمي"),
            tfName, tfTaskTitle, tfSubject, tfGrade, cbType, dpDeadline, btnAdd
        );

        // Add the task, then warn the student if the grade is low
        btnAdd.setOnAction(e -> {
            try {
                if (tfGrade.getText().isEmpty())
                    throw new Exception("يرجى إدخال الدرجة");

                double grade = Double.parseDouble(tfGrade.getText());
                LocalDate date = dpDeadline.getValue();

                // Create the right subclass based on the selected type
                Task newTask = cbType.getValue().equals("واجب") ?
                    new AssignmentTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date) :
                    new ExamTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date);

                taskList.add(newTask);

                if (grade < 60) {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("تحذير ");
                    alert.setHeaderText(null);
                    alert.setContentText("عزيزي " + tfName.getText() + "، تم تمييز المهمة باللون الأحمر لانخفاض الدرجة.");
                    alert.showAndWait();
                }

            // Covers empty grade, non-numeric grade or no type selected
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setContentText("يرجى التأكد من ملىء جميع البيانات بشكل صحيح.");
                alert.show();
            }
        });

        // --- Window layout: form on top, table below ---
        VBox root = new VBox(10, inputSection, taskTable);
        root.setPadding(new Insets(20));
        primaryStage.setScene(new Scene(root, 600, 700));
        primaryStage.setTitle("Academic Performance Optimizer");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
