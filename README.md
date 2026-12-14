# VR&E Student Veteran Organizer

A single-user Java desktop app that helps a student veteran keep track of tasks, requests, follow-ups, expected payments, vendors, and equipment options. It stores data locally. It does not connect to any VA system and does not decide eligibility. Demo data is fictional.

CS 3700 EOL 31 Application Development Project, Indiana Tech, Fall 2026. Dr. Femi Ojo. Author: Andrea Baker.

This folder is part of the [Object-Orientation](../README.md) coursework repo. It also builds on its own.

## Build and test

You need Java 17 or newer and Apache Ant.

```
ant test      # compile and run all JUnit 5 tests
ant compile   # compile only
ant clean     # delete the build folder
ant run       # compile and open the app
```

You can also run it without Ant after compiling:

```
java -cp build/classes vre.app.App
```

Pick **Load demo data**, then **Dashboard**, to see the app with fictional records.

The JUnit 5 console launcher jar is in `lib/`.

## Folders

| Folder | What it holds |
| --- | --- |
| `src/main/java/vre/model` | Data classes: TrackedItem, Task, Request, FollowUp, Payment, Vendor, EquipmentOption, and four enums |
| `src/main/java/vre/app` | App, the starting point with the JOptionPane menu and screens |
| `src/main/java/vre/service` | Validator, ValidationException, and Organizer |
| `src/test/java` | JUnit 5 tests |
| `docs` | Reports 1 and 2, class and package diagrams (PlantUML source, PNG, SVG), and the user-testing checklist |
| `docs/test-data` | Fictional test data saved as CSV. Not real records |

## Status (December 2026)

Done: model layer, Validator, Organizer, first App menu with reminders for user testing, 43 passing tests.
Next: user testing round 1, CSV storage, fuller Swing screens, user guide.

Data stays in memory only for now. Closing the app clears it.

## Change log

All dates are Pacific Time.

| Date | Change | Files | Why |
| --- | --- | --- | --- |
| 2026-12-10 | Added `App` with a `main` method and a JOptionPane menu: Dashboard, Overdue items, Coming up (7 days), Add task, Add request, Add payment, Mark task done, Record payment received, Load demo data, Quit | `src/main/java/vre/app/App.java` | Gives testers something to open and use |
| 2026-12-10 | Overdue items are flagged `[OVERDUE]` on the Dashboard and have their own screen that shows days late | `App.java` | Overdue items are the main thing a student veteran needs to see first |
| 2026-12-10 | Demo data is set relative to today, so there is always an overdue task, an overdue payment, and items coming up | `App.java` | Testing works the same on any day |
| 2026-12-10 | Made `isOverdue()` final in TrackedItem | `src/main/java/vre/model/TrackedItem.java` | Every subclass follows the same overdue rule and only supplies its own date |
| 2026-12-10 | Added 5 tests for the App screens and input helpers (35 to 40 tests) | `src/test/java/vre/app/AppTest.java` | Checks the screens without opening windows |
| 2026-12-10 | Added `ant run` target | `build.xml` | One command to open the app |
| 2026-12-10 | Added a user-testing checklist | `docs/user-testing-round1.md` | Steps and a notes table for testers |
| 2026-12-10 | Added reminder settings in Organizer: `DEFAULT_CHECKIN_DAYS = 30`, `FIRST_REMINDER_DAYS = 5`, `SECOND_REMINDER_DAYS = 1`, plus `getReminders()` | `src/main/java/vre/service/Organizer.java` | One place to change deadline and reminder timing |
| 2026-12-10 | Date boxes for tasks, requests, and payments start filled in with a date 30 days out. The user can change it | `App.java` | Matches the 30-day default check-in |
| 2026-12-10 | Added a Reminders screen and Dashboard flags: `[5-DAY]`, `[1-DAY]`, `[DUE TODAY]`, `[OVERDUE]` | `App.java` | Warns before a deadline, not only after |
| 2026-12-10 | Added 3 reminder tests (40 to 43 tests) | `AppTest.java`, `OrganizerTest.java` | Checks each flag and the 5-day window |
| 2026-12-10 | Saved the demo records as fictional test data in CSV form. Rows are noted as test data, with the expected flag for each one on 2026-12-10 | `docs/test-data/demo-test-data.csv` | Gives testers an answer key to compare against the Dashboard. Also a sample of the columns CsvDataStore will use later |
| 2026-12-13 | Updated diagrams: package diagram now shows `vre.app` with App as done. Class diagrams mark `isOverdue()` as final and add the reminder constants and `getReminders()` to Organizer. PNG and SVG files regenerated | `docs/*.puml`, `docs/*.png`, `docs/*.svg` | Diagrams match the code for Report 2 |
| 2026-12-13 | Fixed Module 7 and Module 8 file names and imports so they compile: `student.java` to `Student.java`, `DateOfBirth.Java` to `DateOfBirth.java` with the `LocalDate` and `Period` imports | `../Module7-Constructors/src/Student.java`, `../Module8-Composition/DateOfBirth.java` | Java needs the file name to match the class name and the `.java` ending |
| 2026-12-13 | Added Report 2 | `docs/Application Development Project Report 2 VR&E Student Veteran Organizer.docx` (Rose converts and uploads) | Module 9 assignment |
| Nov 2026 | Model layer, Validator, Organizer, 35 tests | `vre.model`, `vre.service` | First build of the project |
