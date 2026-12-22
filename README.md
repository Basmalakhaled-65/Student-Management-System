# Student Management System

A desktop application written in **Java 11 (Swing)** that manages students, courses, registration and grades.

## Project Overview

The system covers the basic academic cycle of a student:

- **Students:** add, edit, delete and search (Undergraduate, Graduate, Part-time).
- **Courses:** add, edit, delete, search and duplicate (Core, Elective, Lab).
- **Registration:** register and unregister, with checks for duplicate registration, time conflicts and credit-hour limits (18 / 12 / 9 hours by student type).
- **Grades:** enter marks, then calculate the total, letter grade and GPA.
- **Transcript and Timetable:** per-student views.
- **Notifications and logging:** events appear on screen and are written to `log.txt`.
- **Persistence:** data is saved to `data.ser` using Java serialization.

## How to Run

Open the folder as a Maven project in your IDE and run `studentmanagement.Main`, or from the command line:

```bash
javac -d out -sourcepath src/main/java src/main/java/studentmanagement/Main.java
java -cp out studentmanagement.Main
```

## Project Structure

| Package | Responsibility |
|---|---|
| `models` | Students, courses and enrollments |
| `factories` | Creating students and courses |
| `singletons` | Registration, grade processing and logging |
| `strategies` | Grading algorithms |
| `observers` | Event notification |
| `facade` | Simplified service layer and input validation |
| `proxy` | Lazy creation and auditing of the facade |
| `ui` | Swing user interface |

## SOLID Principles

| Principle | Where | Why |
|---|---|---|
| **Single Responsibility** | `StudentFactory`, `Logger`, each grading strategy | Each of these classes has one job, so it has one reason to change. |
| **Open/Closed** | `GradingStrategy`, `EventObserver` | A new algorithm or observer is a new class; `Subject` and existing strategies stay unchanged. |
| **Liskov Substitution** | Subclasses of `Student` and `Course` | Any subclass works wherever the base type is expected. |
| **Interface Segregation** | `EventObserver`, `GradingStrategy` | Small, focused interfaces, so implementers write only what they need. |
| **Dependency Inversion** | `MainFrame` uses `SchoolService`; `Subject` uses `EventObserver` | Code works against abstractions rather than concrete classes. |

## Design Patterns

| Pattern | Where | Why |
|---|---|---|
| **Singleton** | `Logger`, `CourseRegistrationSystem`, `GradeProcessingSystem` | One shared instance keeps data and logs consistent across the application. |
| **Simple Factory** | `StudentFactory`, `CourseFactory` | Centralizes object creation by type name. |
| **Prototype** | `Course.copy()`, used by "Duplicate Selected" | Creates a new course from an existing one without re-entering its data. |
| **Strategy** | `GradingStrategy` and its three implementations | Different grading weights for standard, graduate and lab cases. |
| **Observer** | `Subject`, `EventObserver`, `LogObserver`, `UiObserver` | The log and the screen react to events without being coupled to the business logic. |
| **Facade** | `SchoolFacade` | Gives the GUI one simple entry point to factories, singletons and validation. |
| **Proxy** | `SchoolFacadeProxy` | Creates the real facade on first use and logs change requests and rejections. |

### Grading Weights

| Strategy | Midterm | Assignments | Final |
|---|---|---|---|
| Standard | 30% | 20% | 50% |
| Graduate | 25% | 25% | 50% |
| Lab | 15% | 60% | 25% |

The lab strategy takes priority: a graduate student in a lab course is graded with the lab weights.

## Possible Improvements

- Move saving and loading out of `CourseRegistrationSystem` into a repository class.
- Split `MainFrame` into one class per tab.
- Replace the `instanceof` checks and factory `switch` statements so new types need no edits to existing code.
- Re-check time conflicts and credit limits when a registered course is edited.
