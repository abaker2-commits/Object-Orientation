# Module 6 Assignment 2: Designing Classes with UML

Andrea Baker, CS 3700 EOL 31, Dr. Femi Ojo

## The design

![UML class diagram](uml/Course-Assignment-UML.png)

I chose a class I actually need. My courses post deadlines in Eastern time, and I live in Pacific time. `Assignment` stores the official Eastern due time and gives me the Pacific time. `ZoneId` handles daylight saving time, so the conversion is always right.

| Class | Role |
| --- | --- |
| `Assignment` | One graded item. Holds title, module, points, Eastern due time, status, and grade. Converts the due time to Pacific, checks if it is overdue, and enforces the order of status changes. |
| `AssignmentStatus` | Enum: NOT_STARTED, IN_PROGRESS, SUBMITTED, GRADED |
| `Course` | Owns a list of assignments (composition). Lists what is upcoming or overdue and works out the current grade. |
| `CourseDemo` | Runs the classes with my real Module 6 schedule. |

## How the code matches the UML

- Every attribute in the diagram is a private field with the same name and type.
- Fields marked `{readOnly}` are `final` and have getters but no setters.
- `pointsEarned [0..1]` is an `Integer` that stays `null` until the work is graded.
- The filled diamond is composition. `Course.addAssignment()` creates each `Assignment`, and `getAssignments()` returns a read-only list.
- The arrow to `AssignmentStatus` is the `status` field.

## Tests

`test/AssignmentTest.java` has 12 JUnit 5 tests that check the time conversion (including summer daylight time), status rules, grade limits, input checks, sorting, and grade math. All 12 pass.

## How to run

From the repo root: `ant test` runs the tests, and `ant run-uml-demo` runs the demo.

Diagram source: `uml/Course-Assignment-UML.puml` (PlantUML). PNG and SVG exports are in the same folder.
