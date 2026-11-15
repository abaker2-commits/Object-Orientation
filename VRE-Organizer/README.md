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
```

The JUnit 5 console launcher jar is in `lib/`.

## Folders

| Folder | What it holds |
| --- | --- |
| `src/main/java/vre/model` | Data classes: TrackedItem, Task, Request, FollowUp, Payment, Vendor, EquipmentOption, and four enums |
| `src/main/java/vre/service` | Validator, ValidationException, and Organizer |
| `src/test/java` | JUnit 5 tests |
| `docs` | Class and package diagrams (PlantUML source, PNG, SVG) |

## Status (November 2026)

Done: model layer, Validator, Organizer, 35 passing tests.
Next: CSV storage, Swing screens, user guide.
