**English** | [العربية](WALKTHROUGH.ar.md)

# Code Walkthrough — Academic Performance Optimizer

This document explains `src/AcademicPerformanceOptimizer.java` part by part, in the order it appears in the file.

**Contents**
1. [Overall design](#1-overall-design)
2. [The `Task` abstract class](#2-the-task-abstract-class)
3. [Subclasses: `AssignmentTask` and `ExamTask`](#3-subclasses-assignmenttask-and-examtask)
4. [The table and its data list](#4-the-table-and-its-data-list)
5. [Table columns](#5-table-columns)
6. [Highlighting low grades](#6-highlighting-low-grades)
7. [The input form](#7-the-input-form)
8. [The Add button](#8-the-add-button)
9. [Window layout and `main`](#9-window-layout-and-main)
10. [How everything works together](#10-how-everything-works-together)

---

## 1. Overall design
The whole app is one file with two parts:

| Part | Classes | Job |
|---|---|---|
| Data model | `Task`, `AssignmentTask`, `ExamTask` | Store one task and decide its priority |
| Interface | `AcademicPerformanceOptimizer` (extends `Application`) | Build the window, read input, show the table |

`AcademicPerformanceOptimizer extends Application` — every JavaFX program extends `Application` and puts its interface code inside `start()`.

---

## 2. The `Task` abstract class
```java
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
```
- **`abstract`** means you cannot create a plain `Task`; you must create one of its subclasses.
- The four fields are **`private`** (encapsulation) and **`final`** (they cannot change after the task is created).
- `LocalDate` stores a date without a time, for example `2026-12-14`.
- The constructor copies the values it receives into the fields. `this.title` means "the field", `title` means "the parameter".

### Getters
```java
public String getTitle() { return title; }
public String getSubject() { return subject; }
public double getSubjectGrade() { return subjectGrade; }
public LocalDate getDeadline() { return deadline; }
```
Because the fields are private, other code reads them through these getters. The table also uses them (see [section 5](#5-table-columns)).

### Smart priority
```java
public String getSmartPriority() {
    return (subjectGrade < 60) ? "قصوى (تحتاج تركيز)" : "❤️ احسنت";
}
```
This uses the **ternary operator** `condition ? valueIfTrue : valueIfFalse`.
- Grade below 60 → "Top priority (needs focus)"
- Grade 60 or above → "Well done"

### The abstract method
```java
public abstract String getType();
```
This method has no body. It is a promise: every subclass **must** write its own `getType()`.

---

## 3. Subclasses: `AssignmentTask` and `ExamTask`
```java
public static class AssignmentTask extends Task {
    public AssignmentTask(String t, String s, double g, LocalDate d) {
        super(t, s, g, d);
    }
    @Override
    public String getType() {
        return "واجب";   // "Assignment"
    }
}
```
- **`extends Task`** — inherits all fields and methods from `Task`, so this class does not repeat them.
- **`super(t, s, g, d)`** — calls the `Task` constructor to store the values.
- **`@Override`** — replaces the abstract `getType()` with a real one.

`ExamTask` is the same, except `getType()` returns `"اختبار"` ("Exam").

**Why this design?** All shared code lives once in `Task`. Adding a new task type later (for example a project) only needs a small new subclass. This is **inheritance** and **polymorphism**: the table calls `getType()` without knowing which subclass it has, and each object answers correctly.

---

## 4. The table and its data list
```java
private final TableView<Task> taskTable = new TableView<>();
private final ObservableList<Task> taskList = FXCollections.observableArrayList();
```
- `TableView<Task>` is the table on the screen; each row is one `Task`.
- `ObservableList` is a list that **notifies** the table when it changes. When a task is added to `taskList`, the table updates by itself — no refresh code is needed.

---

## 5. Table columns
```java
TableColumn<Task, String> colSub = new TableColumn<>("المادة");   // "Subject"
colSub.setCellValueFactory(new PropertyValueFactory<>("subject"));
```
- `TableColumn<Task, String>` — a column whose rows are `Task` objects and whose cells show a `String`.
- `PropertyValueFactory<>("subject")` tells the column to call **`getSubject()`** on each task. The name `"subject"` becomes `get` + `Subject`.

The same pattern creates five columns:

| Column (Arabic) | Meaning | Property | Getter called |
|---|---|---|---|
| المادة | Subject | `subject` | `getSubject()` |
| التاريخ | Date | `deadline` | `getDeadline()` |
| النوع | Type | `type` | `getType()` |
| الأولوية | Priority | `smartPriority` | `getSmartPriority()` |
| عنوان | Title | `title` | `getTitle()` |

```java
taskTable.getColumns().addAll(colSub, colDate, colType, colPrio, colTitle);
taskTable.setItems(taskList);
taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
```
- Adds the columns to the table and connects the table to `taskList`.
- `CONSTRAINED_RESIZE_POLICY` makes the columns fill the full width, so there is no empty extra column. (In JavaFX 20 and later this constant is deprecated; it still works, and the newer equivalent is `CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN`.)

---

## 6. Highlighting low grades
```java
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
```
- A **row factory** decides how each row looks.
- JavaFX calls `updateItem` every time a row is drawn or reused.
- Empty rows get no style. Rows with a grade below 60 get a light red background (`#FCBDBD`). Other rows stay normal.
- The `else` branches that reset the style matter: JavaFX **reuses** row objects, so without them a red style could stay on a row that now shows a good grade.

---

## 7. The input form
```java
VBox inputSection = new VBox(10);
inputSection.setPadding(new Insets(15));
```
- `VBox` stacks its children vertically with 10 px between them.
- `Insets(15)` adds 15 px of space inside the box on every side.

The form contains:

| Control | Purpose |
|---|---|
| `TextField tfName` | Student name (used in the warning message) |
| `TextField tfTaskTitle` | Task title |
| `TextField tfSubject` | Subject name |
| `TextField tfGrade` | Grade from 0 to 100 |
| `ComboBox cbType` | Choose "واجب" (assignment) or "اختبار" (exam) |
| `DatePicker dpDeadline` | Deadline; starts at today with `LocalDate.now()` |
| `Button btnAdd` | Add the task and analyse its priority |

`setPromptText` shows grey hint text inside an empty field. `setMaxWidth(Double.MAX_VALUE)` lets a control stretch to the full width.

---

## 8. The Add button
This is the heart of the program.

```java
btnAdd.setOnAction(e -> {
    try {
        if (tfGrade.getText().isEmpty())
            throw new Exception("يرجى إدخال الدرجة");
```
- `setOnAction` runs the code inside `{ }` when the button is clicked. `e -> { ... }` is a **lambda expression**, a short way to write the event handler.
- If the grade field is empty, the code **throws** an exception on purpose, which jumps straight to `catch`.

### Step 1: read the input
```java
double grade = Double.parseDouble(tfGrade.getText());
LocalDate date = dpDeadline.getValue();
```
`Double.parseDouble` turns the text into a number. If the text is not a number (for example "abc"), it throws an exception.

### Step 2: create the right type of task
```java
Task newTask = cbType.getValue().equals("واجب") ?
    new AssignmentTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date) :
    new ExamTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date);
```
- If the user chose "واجب" → create an `AssignmentTask`, otherwise an `ExamTask`.
- The variable type is `Task` (the parent) — this is polymorphism in action.
- If no type was chosen, `cbType.getValue()` is `null` and `.equals` throws an exception, which is also caught below.

### Step 3: add it to the table
```java
taskList.add(newTask);
```
One line is enough, because `ObservableList` updates the table automatically.

### Step 4: warn about low grades
```java
if (grade < 60) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle("تحذير ");
    alert.setHeaderText(null);
    alert.setContentText("عزيزي " + tfName.getText() + "، تم تمييز المهمة باللون الأحمر لانخفاض الدرجة.");
    alert.showAndWait();
}
```
Shows a warning window that uses the student's name: *"Dear [name], the task was highlighted in red because of the low grade."* `showAndWait()` pauses until the user closes it.

### Step 5: handle errors
```java
} catch (Exception ex) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setContentText("يرجى التأكد من ملىء جميع البيانات بشكل صحيح.");
    alert.show();
}
```
Any problem — empty grade, text instead of a number, or no type selected — ends here and shows: *"Please make sure all fields are filled in correctly."* The program does not crash.

---

## 9. Window layout and `main`
```java
VBox root = new VBox(10, inputSection, taskTable);
root.setPadding(new Insets(20));
primaryStage.setScene(new Scene(root, 600, 700));
primaryStage.setTitle("Academic Performance Optimizer");
primaryStage.show();
```
- `root` stacks the form on top and the table below it.
- A JavaFX window is a **Stage** (the window frame) that shows a **Scene** (the content). The scene is 600 × 700 pixels.

```java
public static void main(String[] args) {
    launch(args);
}
```
`launch` starts JavaFX, which then calls `start()`.

---

## 10. How everything works together
```
User fills the form and clicks "Add"
        │
        ▼
Read grade, date and type ──(invalid input)──► Error alert
        │
        ▼
Create AssignmentTask or ExamTask
        │
        ▼
taskList.add(task) ──► table updates automatically
        │                     │
        │                     ▼
        │          getSmartPriority() and getType() fill the cells
        │          row factory colours rows with grade < 60 red
        ▼
grade < 60 ? ──yes──► Warning alert with the student's name
```
