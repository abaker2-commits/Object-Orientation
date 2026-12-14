# User Testing Round 1: VR&E Student Veteran Organizer

Version: App menu, December 10, 2026 (Pacific Time)
Tester: ____________   Date: ____________   Computer and Java version: ____________

All data is fictional. The demo records are saved as test data in `docs/test-data/demo-test-data.csv`. Use it as the answer key for steps 2 to 4a. Please don't type real names, dates of birth, or Social Security numbers.

## Setup

1. Open a terminal in the `VRE-Organizer` folder.
2. Run `ant run`. (Or `ant compile`, then `java -cp build/classes vre.app.App`.)

## Tasks to try

| # | Try this | What should happen | Pass? | Notes |
| --- | --- | --- | --- | --- |
| 1 | Pick **Dashboard** before adding anything | Says "Nothing pending" | | |
| 2 | Pick **Load demo data**, then **Dashboard** | 5 items, most urgent first. Two marked [OVERDUE]. Total still owed $134.50 | | |
| 3 | Pick **Overdue items** | Shows 2 items with days late | | |
| 4 | Pick **Coming up (7 days)** | Shows the enrollment form and the laptop check-in | | |
| 4a | Pick **Reminders (5 and 1 day)** | Shows 2 items: the laptop check-in as [1-DAY] and the enrollment form as [5-DAY] | | |
| 4b | Start **Add task** and look at the date box | It's filled in with a date 30 days from today | | |
| 5 | **Add task** with a due date in the past | Shows a "Please fix" message | | |
| 6 | **Add task** with a blank title | Shows "Title is required" | | |
| 7 | **Add task** with a date typed as 12/15/2026 | Asks you to type it like 2026-12-15 | | |
| 8 | **Add request**, pick a category, set a check-in date | Request appears on the Dashboard on that date | | |
| 9 | **Add payment** for $100 due next week | Shows on the Dashboard, total still owed goes up | | |
| 10 | **Record payment received** on P-0001 for $134.50 | Says still owed $0.00. P-0001 leaves the Dashboard | | |
| 11 | **Mark task done** on T-0001 | T-0001 leaves the Dashboard and Overdue items | | |
| 12 | Type a note with 123-45-6789 in a title | Blocked with a Social Security number warning | | |
| 13 | Press Cancel on any screen | Goes back to the menu without an error | | |

## Quick questions

1. What was confusing or slow?
2. Were the overdue and reminder flags easy to spot? Are 5 days and 1 day the right timing?
3. What would you want to see first when you open the app?
4. Anything missing that you'd need for VR&E paperwork?
5. On a scale of 1 to 5, how easy was it to use?
