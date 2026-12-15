**English** | [العربية](README.ar.md)

# Academic Performance Optimizer

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-GUI-blue?style=flat)

A JavaFX desktop app that helps students decide what to focus on. You enter your assignments and exams together with your current grade in each subject, and the app flags the subjects where you are struggling.

![Academic Performance Optimizer](screenshots/app.png)

*Tasks with a grade below 60 are highlighted in red and marked as top priority.*

## Features
- Add tasks (assignment or exam) with a title, subject, grade and deadline
- Tasks are shown in a table: subject, date, type, priority and title
- Subjects with a grade below 60 get **top priority** and are highlighted in red
- A warning appears when a low grade is entered
- Error message for missing or invalid input
- Arabic user interface

## Screenshots
| Low-grade warning | Input validation |
|---|---|
| ![Warning when a grade is below 60](screenshots/low-grade-warning.png) | ![Error when the form is incomplete](screenshots/input-error.png) |
| Shown when a task with a grade below 60 is added, using the student's name | Shown when a field is missing or the grade is not a number |

## Skills shown
| Area | How it is used |
|---|---|
| Abstract classes | `Task` is abstract and defines `getType()` |
| Inheritance | `AssignmentTask` and `ExamTask` extend `Task` |
| Polymorphism | Each subclass returns its own type |
| JavaFX | `TableView`, `ObservableList`, `DatePicker`, `ComboBox`, `Alert` |
| Event handling | Lambda expression on the Add button |
| Exception handling | `try/catch` for invalid input |

## Project structure
```
academic-performance-optimizer/
├── src/
│   └── AcademicPerformanceOptimizer.java   # whole app: model classes + interface
├── docs/
│   ├── WALKTHROUGH.md                      # step-by-step code explanation
│   └── WALKTHROUGH.ar.md
└── screenshots/                        # app screenshots
```

## Team and my role
This was a **team project** submitted as the **final practical exam** of a university course.

- **My role:** I wrote the entire application myself — the class design, the JavaFX interface, the table logic and the input validation.
- I also coordinated the team: I divided the code into parts and assigned each teammate a part to explain during the presentation.

## How to run
**Option 1 — VS Code, NetBeans or IntelliJ:** open the project and run `AcademicPerformanceOptimizer`. If your JDK does not include JavaFX, add the JavaFX SDK `lib` folder to the project's module path.

**Option 2 — command line** with the [JavaFX SDK](https://gluonhq.com/products/javafx/) (replace `PATH_TO_FX` with the folder where you extracted it):
```bash
javac --module-path "PATH_TO_FX/lib" --add-modules javafx.controls -d out src/AcademicPerformanceOptimizer.java
java  --module-path "PATH_TO_FX/lib" --add-modules javafx.controls -cp out AcademicPerformanceOptimizer
```
If your JDK already includes JavaFX (for example Zulu JDK FX or Liberica Full JDK), plain `javac` and `java` are enough.

## Code explanation
Read the full step-by-step explanation in **[docs/WALKTHROUGH.md](docs/WALKTHROUGH.md)**.

## Ideas for improvement
- Save tasks in an SQLite database so they are kept after closing the app
- Sort the table by deadline or priority
- Allow editing and deleting tasks

---
*Team project — Information Systems, Taibah University.*
