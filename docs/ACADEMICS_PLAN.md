# Rooted: Academics plan

## Goal
Run the exam plan (21 Dec 2026 to 17 Jan 2027, exams from 18 Jan) inside Rooted: today's blocks, a tick for everything done, and alarms on time.

## Decisions
- Academics is reached from a card on Home. No new bottom tab.
- Every study block, test, review, topic and lab step can be ticked and unticked.
- Full alarm (default alarm sound, repeats until Stop): 05:30, 08:00, 10:30 and the first evening test (18:00; 19:00 on 1 Jan).
- Normal notification: later tests and reviews. No reminder: optional afternoon block.
- Offline. No new accounts or network calls.

## Data
- Content: `app/src/main/assets/academics/academics_plan.json` (converted from the spreadsheet, read only).
- Ticks: one Room table `academic_check(itemId TEXT primary key, done INTEGER, updatedAt INTEGER)`, database 7 to 8.
- A tick shows as done if the row says so; with no row, use `initialDone` from the JSON.
- Ids: blocks use the JSON id; topics `CLD-001:read|recall|practised`; labs `lab1:explained|code|checked`; open items `open1`.

## Screens
1. Home: an Academics card in TODAY showing the next block and "x of y". The "of 3 done" count becomes "of 4". The card gets a tick when all required items today are done. Days outside the plan show no card, and the count stays at 3.
2. Academics, Today: date, previous/next day, blocks with times and ticks, days left to exams.
3. Academics, Units: eight units with % read, recalled and practised, then topics grouped by section.
4. Academics, Labs and open items.

Follow the existing editorial style: hairlines, ContentRow, ScreenHeader, design tokens.

## Reminders
- `AlarmManager.setAlarmClock`; schedule the next reminder, then the one after when it fires.
- Permissions: POST_NOTIFICATIONS (asked when reminders are switched on), USE_EXACT_ALARM, SCHEDULE_EXACT_ALARM (maxSdkVersion 32), RECEIVE_BOOT_COMPLETED.
- Reschedule after reboot, app update, and time or time zone change.
- Two channels: alarm (alarm sound, USAGE_ALARM, insistent, Stop action) and normal.
- No alarm for a block already ticked.
- A "Test alarm in 1 minute" button.

## Steps (build, check on the phone, confirm, then push)
1. Merge chore/cleanup into master, delete stray scripts, add the plan files.
2. Data layer: JSON loader, Room v8, repository, unit tests.
3. Home card and Academics Today screen.
4. Reminders and alarms.
5. Units, topics, labs and open items.
6. Skip or move a block (class clashes, 4 to 15 Jan) and choose the alarm tone.
7. Optional: error log and test scores.

## Rules for every step
- Start with an audit and report it before editing.
- Do not change Kotlin, AGP, Gradle wrapper, Compose BOM or JDK settings.
- Commit locally. Push only after Kiama says "confirmed".
