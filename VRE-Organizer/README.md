# VR\&E Student Veteran Organizer

A single-user Java desktop app that helps a student veteran keep track of tasks, requests, follow-ups, expected payments, vendors, and equipment options. It does not connect to any VA system and does not decide eligibility. Demo data is fictional.

CS 3700 EOL 31 Application Development Project, Indiana Tech, Fall 2026. Dr. Femi Ojo. Author: Andrea Baker.

This folder is part of the [Object-Orientation](../README.md) coursework repo. It also builds on its own.

## What the app does

The app opens a menu with these choices:

|Menu choice|What it shows or does|
|-|-|
|Dashboard|Every pending task, request, and payment in one list, most urgent first, with counts and the total still owed|
|Overdue items|Only the items past their date, with how many days late|
|Reminders (5 and 1 day)|Items due within 5 days|
|Coming up (7 days)|Items due in the next week|
|Add task, Add request, Add payment|Adds a record. The date box starts 30 days out and can be changed|
|Mark task done|Takes a task off the Dashboard|
|Record payment received|Lowers the balance. A payment paid in full leaves the Dashboard|
|Load demo data|Adds fictional records so there is something to test|
|Quit|Closes the app|

Each Dashboard line has a flag in front of it:

|Flag|Meaning|
|-|-|
|`\[OVERDUE]`|The date has passed|
|`\[DUE TODAY]`|Due today|
|`\[1-DAY]`|Due tomorrow|
|`\[5-DAY]`|Due within 5 days|

Bad input, like a blank title, a past due date, a date typed the wrong way, or anything that looks like a Social Security number, gets a "Please fix" message instead of a crash.

Data stays in memory only for now. Closing the app clears it.

## Build, test, and run

You need Java 17 or newer and Apache Ant.

```
ant test      # compile and run all JUnit 5 tests
ant compile   # compile only
ant run       # compile and open the app
ant clean     # delete the build folder
```

You can also run it without Ant after compiling:

```
java -cp build/classes vre.app.App
```

Pick **Load demo data**, then **Dashboard**, to see the app with fictional records.

The JUnit 5 console launcher jar is in `lib/`.

## Folders and packages

|Folder|Package|What it holds|
|-|-|-|
|`src/main/java/vre/model`|`vre.model`|Data classes: TrackedItem (abstract), Task, Request, FollowUp, Payment, Vendor, EquipmentOption, and four enums|
|`src/main/java/vre/service`|`vre.service`|Validator, ValidationException, and Organizer|
|`src/main/java/vre/app`|`vre.app`|App, the starting point with the menu and screens|
|`src/test/java/vre/...`|same as above|JUnit 5 tests, in the same package as the class each one tests|
|`docs`||Reports, class and package diagrams (PlantUML source, PNG, SVG), and the user-testing checklist|
|`docs/test-data`||Fictional test data saved as CSV. Not real records|

App calls the service layer, and the service layer uses the model. The model never calls up to the other layers.

Planned packages: `vre.storage` for saving to CSV and `vre.ui` for fuller Swing screens.

## Testing

43 JUnit 5 tests, all passing. GitHub Actions runs them on every push.

|Test file|Tests|
|-|-|
|OrganizerTest|13|
|ValidatorTest|8|
|AppTest|7|
|RequestTest|6|
|TaskTest|4|
|PaymentTest|3|
|EquipmentAndVendorTest|2|

User testing round 1 uses [docs/user-testing-round1.md](docs/user-testing-round1.md). The demo records in [docs/test-data/demo-test-data.csv](docs/test-data/demo-test-data.csv) work as the answer key.

## Status (December 2026)

Done: model layer, Validator, Organizer, App menu with overdue and reminder screens, 43 passing tests, Report 1 (Module 6), and Report 2 (Module 9).

Next: user testing round 1, CSV storage, fuller Swing screens, and the user guide.

## Change log

All dates are Pacific Time. Newest first.

|Date|Change|Files|Why|
|-|-|-|-|
|2026-12-13|Added Report 2|`docs/`|Module 9 assignment|
|2026-12-13|Updated diagrams. The package diagram shows `vre.app` with App as done. The class diagrams mark `isOverdue()` as final and add the reminder constants and `getReminders()` to Organizer|`docs/\*.puml`, `docs/\*.png`, `docs/\*.svg`|Diagrams match the code|
|2026-12-13|Rewrote this README with a feature list, flags, packages, and test counts|`README.md`|Easier to see what the app does|
|2026-12-10|Saved the demo records as fictional test data in CSV form, with the expected flag for each one on 2026-12-10|`docs/test-data/demo-test-data.csv`|An answer key for testers and a sample of the columns CSV storage will use|
|2026-12-10|Added 3 reminder tests (40 to 43 tests)|`AppTest.java`, `OrganizerTest.java`|Checks each flag and the 5-day window|
|2026-12-10|Added a Reminders screen and Dashboard flags: `\[5-DAY]`, `\[1-DAY]`, `\[DUE TODAY]`, `\[OVERDUE]`|`App.java`|Warns before a deadline, not only after|
|2026-12-10|Date boxes for tasks, requests, and payments start filled in with a date 30 days out|`App.java`|Matches the 30-day default check-in|
|2026-12-10|Added reminder settings in Organizer: `DEFAULT\_CHECKIN\_DAYS = 30`, `FIRST\_REMINDER\_DAYS = 5`, `SECOND\_REMINDER\_DAYS = 1`, plus `getReminders()`|`Organizer.java`|One place to change deadline and reminder timing|
|2026-12-10|Added a user-testing checklist|`docs/user-testing-round1.md`|Steps and a notes table for testers|
|2026-12-10|Added `ant run` target|`build.xml`|One command to open the app|
|2026-12-10|Added 5 tests for the App screens and input helpers (35 to 40 tests)|`AppTest.java`|Checks the screens without opening windows|
|2026-12-10|Made `isOverdue()` final in TrackedItem|`TrackedItem.java`|Every subclass follows the same overdue rule and only supplies its own date|
|2026-12-10|Demo data is set relative to today, so there is always something overdue and something coming up|`App.java`|Testing works the same on any day|
|2026-12-10|Overdue items are flagged on the Dashboard and have their own screen that shows days late|`App.java`|Overdue items are what a student veteran needs to see first|
|2026-12-10|Added `App` with a `main` method and a JOptionPane menu|`src/main/java/vre/app/App.java`|Gives testers something to open and use|
|Nov 2026|Model layer, Validator, Organizer, 35 tests, Report 1|`vre.model`, `vre.service`, `docs/`|First build of the project|



