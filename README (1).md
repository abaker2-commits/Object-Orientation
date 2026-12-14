# Object-Orientation
Work for this class fall 2026

CS 3700 EOL 31, Indiana Tech, Dr. Femi Ojo. Andrea Baker.

| Folder or file | Assignment |
| --- | --- |
| `LoopContrl.java`, `LoopContrl_UML.png` | Loop control: ranges, averages, and primes |
| `multiUse.java` | Overloaded methods with numeric promotion |
| `LoginCheck.java` | Login check with dialog boxes |
| `MatrixMultiply.java` | Module 5: Matrix multiplication with enhanced for loops |
| `Module6-JUnit/` | Module 6 Assignment 1: JUnit Testing |
| `Module6-UML/` | Module 6 Assignment 2: Designing Classes with UML |
| `Module7-Constructors/` | Module 7: Constructors |
| `Module8-Composition/` | Module 8: Composition with a DateOfBirth class |
| `VRE-Organizer/` | Final project: VR&E Student Veteran Organizer (Report 1 in Module 6, Report 2 in Module 9). Run it with `ant run` inside that folder |

## Build

`ant test` compiles every assignment and the final project, then runs every JUnit 5 test. It needs Java 17 or newer. GitHub Actions runs the same build on each push. The Module 7 and Module 8 folders are not part of the Ant build yet. The JUnit jar is in `lib/`.
