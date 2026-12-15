[English](WALKTHROUGH.md) | **العربية**

<div dir="rtl">

# شرح الكود: محسّن الأداء الأكاديمي

هذا الملف يشرح `src/AcademicPerformanceOptimizer.java` جزء جزء، بنفس ترتيبه في الملف.

**المحتويات**
1. التصميم العام
2. الكلاس المجرد `Task`
3. الكلاسات الأبناء: `AssignmentTask` و`ExamTask`
4. الجدول وقائمة البيانات
5. أعمدة الجدول
6. تلوين الدرجات المنخفضة
7. نموذج الإدخال
8. زر الإضافة
9. ترتيب النافذة والدالة `main`
10. كيف تشتغل الأجزاء مع بعض

---

## 1. التصميم العام
البرنامج كله في ملف واحد، وينقسم لجزئين:

| الجزء | الكلاسات | وظيفته |
|---|---|---|
| البيانات | `Task`، و`AssignmentTask`، و`ExamTask` | تخزين المهمة وتحديد أولويتها |
| الواجهة | `AcademicPerformanceOptimizer`، ويورث من `Application` | بناء النافذة، وقراءة المدخلات، وعرض الجدول |

أي برنامج JavaFX لازم يورث من `Application`، ويحط كود الواجهة داخل الدالة `start()`.

---

## 2. الكلاس المجرد `Task`

</div>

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

<div dir="rtl">

- **`abstract`** معناها إنك ما تقدر تسوي كائن من `Task` مباشرة، لازم تسوي كائن من واحد من أبنائه.
- الحقول الأربعة **`private`**، وهذا هو التغليف (Encapsulation)، و**`final`** يعني ما تتغير قيمتها بعد ما تنشأ المهمة.
- `LocalDate` تخزن تاريخ بدون وقت، مثل `2026-12-14`.
- الـ Constructor ياخذ القيم وينسخها في الحقول. `this.title` يقصد الحقل، و`title` لحالها يقصد المتغير اللي جا في البراميتر.

### دوال القراءة (Getters)

</div>

```java
public String getTitle() { return title; }
public String getSubject() { return subject; }
public double getSubjectGrade() { return subjectGrade; }
public LocalDate getDeadline() { return deadline; }
```

<div dir="rtl">

بما إن الحقول `private`، الكود الثاني يقرأها من خلال هذي الدوال. والجدول نفسه يستخدمها، وشرحت كيف في القسم 5.

### الأولوية الذكية

</div>

```java
public String getSmartPriority() {
    return (subjectGrade < 60) ? "قصوى (تحتاج تركيز)" : "❤️ احسنت";
}
```

<div dir="rtl">

هنا استخدمت **المعامل الثلاثي**، وصيغته `الشرط ? القيمة_إذا_صح : القيمة_إذا_غلط`.
- إذا الدرجة أقل من 60، ترجع "قصوى (تحتاج تركيز)".
- وإذا 60 أو أكثر، ترجع "احسنت".

### الدالة المجردة

</div>

```java
public abstract String getType();
```

<div dir="rtl">

هذي الدالة ما لها جسم. هي مثل العقد: أي كلاس يورث من `Task` **لازم** يكتب نسخته الخاصة من `getType()`.

---

## 3. الكلاسات الأبناء: `AssignmentTask` و`ExamTask`

</div>

```java
public static class AssignmentTask extends Task {
    public AssignmentTask(String t, String s, double g, LocalDate d) {
        super(t, s, g, d);
    }
    @Override
    public String getType() {
        return "واجب";
    }
}
```

<div dir="rtl">

- **`extends Task`** يعني إنه يورث كل الحقول والدوال من `Task`، فما يحتاج يكررها.
- **`super(t, s, g, d)`** يستدعي الـ Constructor حق `Task` عشان يخزن القيم.
- **`@Override`** يعني إنه يكتب نسخته الخاصة من `getType()` بدل النسخة المجردة.

و`ExamTask` نفسه بالضبط، بس `getType()` فيه ترجع `"اختبار"`.

**ليش صممته كذا؟** لأن الكود المشترك ينكتب مرة وحدة بس في `Task`. ولو حبيت أضيف نوع جديد بعدين، مثلاً مشروع، أسوي كلاس ابن صغير وخلاص. وهذا هو **الوراثة** و**تعدد الأشكال**: الجدول يستدعي `getType()` بدون ما يعرف أي نوع من الأبناء عنده، وكل كائن يرد بالجواب الصح حق نوعه.

---

## 4. الجدول وقائمة البيانات

</div>

```java
private final TableView<Task> taskTable = new TableView<>();
private final ObservableList<Task> taskList = FXCollections.observableArrayList();
```

<div dir="rtl">

- `TableView<Task>` هو الجدول اللي يطلع على الشاشة، وكل صف فيه مهمة وحدة.
- `ObservableList` قائمة **تنبّه** الجدول لما تتغير. فأول ما تنضاف مهمة لـ `taskList`، الجدول يتحدث لحاله، وما يحتاج تكتب كود تحديث.

---

## 5. أعمدة الجدول

</div>

```java
TableColumn<Task, String> colSub = new TableColumn<>("المادة");
colSub.setCellValueFactory(new PropertyValueFactory<>("subject"));
```

<div dir="rtl">

- `TableColumn<Task, String>` يعني عمود صفوفه كائنات `Task`، وخلاياه تعرض نص `String`.
- `PropertyValueFactory<>("subject")` يقول للعمود يستدعي **`getSubject()`** من كل مهمة. يعني كلمة `"subject"` تتحول تلقائياً إلى `get` + `Subject`.

وبنفس الطريقة انبنت خمسة أعمدة:

| العمود | الخاصية | الدالة اللي تنستدعى |
|---|---|---|
| المادة | `subject` | `getSubject()` |
| التاريخ | `deadline` | `getDeadline()` |
| النوع | `type` | `getType()` |
| الأولوية | `smartPriority` | `getSmartPriority()` |
| عنوان | `title` | `getTitle()` |

</div>

```java
taskTable.getColumns().addAll(colSub, colDate, colType, colPrio, colTitle);
taskTable.setItems(taskList);
taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
```

<div dir="rtl">

- السطر الأول يضيف الأعمدة للجدول، والثاني يربط الجدول بالقائمة `taskList`.
- `CONSTRAINED_RESIZE_POLICY` يخلي الأعمدة تعبي عرض الجدول كامل، فما يطلع عمود فاضي زيادة على الجنب. وهذي الطريقة صارت قديمة (Deprecated) من JavaFX 20، بس للحين تشتغل، والبديل الجديد لها `CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN`.

---

## 6. تلوين الدرجات المنخفضة

</div>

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

<div dir="rtl">

- الـ **Row Factory** هو اللي يحدد شكل كل صف.
- JavaFX يستدعي `updateItem` كل مرة يرسم فيها صف، أو يعيد استخدامه.
- الصف الفاضي ما ياخذ أي تنسيق. والصف اللي درجته أقل من 60 تصير خلفيته حمراء فاتحة (`#FCBDBD`). وباقي الصفوف تظل عادية.
- انتبه لأهمية جزء `else` اللي يرجّع التنسيق فاضي. JavaFX **يعيد استخدام** الصفوف، فلو ما كان موجود، ممكن يظل اللون الأحمر على صف صار فيه درجة عالية.

---

## 7. نموذج الإدخال

</div>

```java
VBox inputSection = new VBox(10);
inputSection.setPadding(new Insets(15));
```

<div dir="rtl">

- `VBox` يرتب العناصر فوق بعض، وبين كل عنصر والثاني 10 بكسل.
- `Insets(15)` يترك فراغ 15 بكسل داخل الصندوق من كل الجهات.

والنموذج فيه:

| العنصر | وظيفته |
|---|---|
| `TextField tfName` | اسم الطالب، ويطلع في رسالة التنبيه |
| `TextField tfTaskTitle` | عنوان المهمة |
| `TextField tfSubject` | اسم المادة |
| `TextField tfGrade` | الدرجة من 0 إلى 100 |
| `ComboBox cbType` | تختار منه واجب أو اختبار |
| `DatePicker dpDeadline` | تاريخ التسليم، ويبدأ من تاريخ اليوم بـ `LocalDate.now()` |
| `Button btnAdd` | يضيف المهمة ويحلل أولويتها |

`setPromptText` يكتب نص رمادي داخل الخانة لما تكون فاضية، كتلميح للمستخدم. و`setMaxWidth(Double.MAX_VALUE)` يخلي العنصر يتمدد على العرض كامل.

---

## 8. زر الإضافة
هذا قلب البرنامج.

</div>

```java
btnAdd.setOnAction(e -> {
    try {
        if (tfGrade.getText().isEmpty())
            throw new Exception("يرجى إدخال الدرجة");
```

<div dir="rtl">

- `setOnAction` يشغّل الكود اللي داخل `{ }` لما ينضغط الزر. و`e -> { ... }` اسمه **تعبير Lambda**، وهو طريقة مختصرة لكتابة الحدث.
- إذا خانة الدرجة فاضية، الكود **يرمي** استثناء بشكل متعمد، فينتقل مباشرة لجزء `catch`.

### الخطوة 1: قراءة المدخلات

</div>

```java
double grade = Double.parseDouble(tfGrade.getText());
LocalDate date = dpDeadline.getValue();
```

<div dir="rtl">

`Double.parseDouble` يحوّل النص لرقم. وإذا النص مو رقم، مثلاً "abc"، يرمي استثناء.

### الخطوة 2: إنشاء المهمة بالنوع الصح

</div>

```java
Task newTask = cbType.getValue().equals("واجب") ?
    new AssignmentTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date) :
    new ExamTask(tfTaskTitle.getText(), tfSubject.getText(), grade, date);
```

<div dir="rtl">

- إذا المستخدم اختار "واجب"، ينشئ `AssignmentTask`. وإذا لا، ينشئ `ExamTask`.
- لاحظ إن نوع المتغير `Task`، يعني الكلاس الأب. وهذا تعدد الأشكال عملياً.
- وإذا المستخدم ما اختار نوع، تكون `cbType.getValue()` قيمتها `null`، فـ `.equals` يرمي استثناء، وينمسك هو بعد في `catch`.

### الخطوة 3: إضافتها للجدول

</div>

```java
taskList.add(newTask);
```

<div dir="rtl">

سطر واحد يكفي، لأن `ObservableList` يحدّث الجدول تلقائياً.

### الخطوة 4: التنبيه على الدرجة المنخفضة

</div>

```java
if (grade < 60) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle("تحذير ");
    alert.setHeaderText(null);
    alert.setContentText("عزيزي " + tfName.getText() + "، تم تمييز المهمة باللون الأحمر لانخفاض الدرجة.");
    alert.showAndWait();
}
```

<div dir="rtl">

تطلع نافذة تحذير فيها اسم الطالب. و`showAndWait()` يوقف البرنامج لين يسكّر المستخدم النافذة.

### الخطوة 5: التعامل مع الأخطاء

</div>

```java
} catch (Exception ex) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setContentText("يرجى التأكد من ملىء جميع البيانات بشكل صحيح.");
    alert.show();
}
```

<div dir="rtl">

أي مشكلة توصل هنا: درجة فاضية، أو نص بدل رقم، أو نوع ما انختار. ويطلع للمستخدم "يرجى التأكد من ملىء جميع البيانات بشكل صحيح"، والبرنامج ما يطيح.

---

## 9. ترتيب النافذة والدالة `main`

</div>

```java
VBox root = new VBox(10, inputSection, taskTable);
root.setPadding(new Insets(20));
primaryStage.setScene(new Scene(root, 600, 700));
primaryStage.setTitle("Academic Performance Optimizer");
primaryStage.show();
```

<div dir="rtl">

- `root` يحط النموذج فوق والجدول تحته.
- النافذة في JavaFX عبارة عن **Stage**، وهو إطار النافذة، ويعرض **Scene**، وهو المحتوى. والمحتوى هنا حجمه 600 × 700 بكسل.

</div>

```java
public static void main(String[] args) {
    launch(args);
}
```

<div dir="rtl">

`launch` يشغّل JavaFX، وهو بدوره يستدعي `start()`.

---

## 10. كيف تشتغل الأجزاء مع بعض

</div>

```
المستخدم يعبي النموذج ويضغط "إضافة"
        │
        ▼
قراءة الدرجة والتاريخ والنوع ──(مدخلات غلط)──► رسالة خطأ
        │
        ▼
إنشاء AssignmentTask أو ExamTask
        │
        ▼
taskList.add(task) ──► الجدول يتحدث تلقائياً
        │                     │
        │                     ▼
        │          getSmartPriority() و getType() يعبون الخلايا
        │          الـ Row Factory يلون صفوف الدرجات الأقل من 60 بالأحمر
        ▼
الدرجة أقل من 60؟ ──نعم──► تحذير فيه اسم الطالب
```
