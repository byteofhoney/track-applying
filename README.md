# TrackApplying

An Android app that helps university students track internship and job applications:
deadlines, status, reminders and which CV version was sent to which company.

## Project status

| Assignment | Focus | Status |
|---|---|---|
| 1 | Plan, design and prototype | Done |
| 2 | UI, navigation and reusable components | Done |
| 3 | Local database, full CRUD, validation, reminders | Done |
| 4 | Testing, polish, release APK, demo | Planned |

## Features

| Feature | How it works |
|---|---|
| Applications | Add, view, edit and delete applications (company, role, deadline, status, CV, reminder, notes), saved on the phone |
| Validation | Required fields, length limits, deadline range and clear error messages; a delete asks for confirmation |
| Search, filter and sort | Live search by company or role, status chips, and a sort menu |
| CV versions | Add, edit and delete CV versions, link one to each application, see how many applications use it |
| Deadline reminders | A notification arrives around 9 AM, the chosen number of days before the deadline. Tapping it opens that application |
| Notification permission | Asked after the first save on Android 13 and newer. If denied, the app keeps working and shows a "Reminders are off" banner with a Turn on button |
| Statistics | Total, count per status and the next upcoming deadline, calculated from the data |
| Settings | Default reminder days and a light/dark theme switch |
| Persistence | Data is stored in a local Room (SQLite) database and survives closing and reopening the app |

## Known limitations

- The default reminder days and the theme choice reset when the app closes.
- Date applied is set to today automatically and is not entered in the form.
- Reminders arrive around 9 AM, not at an exact minute, because Android may delay background work. If notifications are off when a reminder is due that reminder is not replayed later.
- A CV version stores a name and note only not the CV file.
- No login or user accounts, by design.

## Screens

Home, Drawer menu, Add / Edit application, Application detail, Search and filter, CV versions, Statistics, Settings.
The screen flow is in [docs/screen-flow.md](docs/screen-flow.md).

## Database

Two Room tables, `applications` and `cv_versions`, linked by a foreign key.
See [docs/schema.md](docs/schema.md) for the diagram and
[docs/requirements-status.md](docs/requirements-status.md) for the status of every requirement.

## Tech stack

- Kotlin and Jetpack Compose (native Android), Material 3
- Room database (SQLite) with KSP
- WorkManager for scheduled reminders and the notification system
- Navigation Compose with a navigation drawer
- MVVM: ViewModels with StateFlow and a repository layer behind an interface
- Poppins font, outlined Material icons
- Minimum Android 7.0 (API 24)
- JUnit unit tests and instrumented database tests

## Project structure

```
app/src/main/java/com/task/trackapplying
  data/model        data classes and rules (deadline, search, statistics, settings)
  data/local        Room tables, DAOs, converters, database
  data/repository   repository interfaces, the Room repository and the in-memory versions
  data/sample       sample data used by previews and tests only
  notifications     reminder timing rules, worker, scheduler, permission helpers
  ui/components     shared UI components
  ui/navigation     routes, drawer and navigation graph
  ui/home, edit, detail, search, cv, stats, settings   one folder per screen
  ui/theme          colours, typography, spacing, shapes
```

Screens only talk to repository interfaces. 

## Setup

1. Open Android Studio.
2. Clone the repo: `git clone https://github.com/byteofhoney/track-applying.git`
3. Open the folder in Android Studio and wait for Gradle sync to finish.
4. Create or choose an emulator (Android 7.0 or newer) or connect a phone with USB debugging.
   Use Android 13 or newer to see the notification permission dialog.
5. Click Run. The app starts empty.

**To see a reminder quickly:** add an application due in 3 days with "3 days before" and allow notifications.
The reminder day is today, so a notification arrives after about a minute even if you close the app.

## Tests

- Unit tests (run on your computer): right-click `app/src/test` and choose Run Tests.
- Database and notification tests (need an emulator or phone): right-click `app/src/androidTest` and choose Run Tests.