# TrackApplying

An Android app that helps university students track internship and job applications:
deadlines, status and which CV version was sent to which company.

**Course:** Mobile Application Development
**Author:** Abeera Sheikh

## Project status

| Assignment | Focus | Status |
|---|---|---|
| 1 | Plan, design and prototype | Done |
| 2 | UI, navigation and reusable components with sample data | Done |
| 3 | Local database, reminders, saved settings | Planned |
| 4 | Testing, polish, release APK, demo | Planned |

**Important:** in this version all data is sample data kept in memory.
Data can add, edit and delete items while the app is open but everything resets when the app closes.
There is no database yet and no notifications yet.

## Screens built

| Screen | What it does |
|---|---|
| Home | List of applications with deadline badges and status filter chips, plus an add button |
| Drawer menu | Hamburger menu to Home, Documents (CVs), Statistics and Settings |
| Add / Edit application | Form with date picker, dropdowns, notes and error messages; the same screen edits an existing application |
| Application detail | All details of one application, with Edit and Delete (asks for confirmation) |
| Search and filter | Live search by company or role, status chips and a sort menu |
| CV versions | Add, edit and delete CV versions; shows how many applications use each |
| Statistics | Total, count per status and the next upcoming deadline, calculated from the data |
| Settings | Default reminder days and a light/dark theme switch |

The screen flow is in [docs/screen-flow.md](docs/screen-flow.md).

## Reusable components

All in `ui/components`.

| Component | Used on |
|---|---|
| AppTopBar (MenuTopBar, BackTopBar) | Every screen |
| ApplicationCard and DeadlineBadge | Home, Search |
| FilterChipsRow | Home, Search |
| AppTextField | Add/Edit, CV dialog |
| AppDropdownField and DatePickerField | Add/Edit |
| PrimaryButton, DangerOutlinedButton | Add/Edit, Detail, empty states |
| AddFab | Home, CV versions |
| EmptyState | Home, Search, CV versions, Statistics, Detail |
| ConfirmDialog | Detail, CV versions |
| StatusChip | Detail |

Colours, fonts, spacing and shapes come from one theme in `ui/theme` (light and dark).

## Tech stack

- Kotlin and Jetpack Compose (native Android), Material 3
- Navigation Compose with a navigation drawer
- MVVM: ViewModels with StateFlow and a repository layer
- Poppins font, Material icons (outlined)
- Minimum Android 7.0 (API 24)
- Unit tests with JUnit

## Project structure

```
app/src/main/java/com/task/trackapplying
  data/model        data classes and rules (deadline, search, statistics, settings)
  data/repository   repository interfaces and in-memory versions
  data/sample       sample data
  ui/components     shared UI components
  ui/navigation     routes, drawer and navigation graph
  ui/home, edit, detail, search, cv, stats, settings   one folder per screen
  ui/theme          colours, typography, spacing, shapes
```

The screens only talk to the repository interfaces later swap the in memory versions for a Room database without changing the screens.

## How to run

1. Have Android Studio.
2. Clone the repo: `git clone https://github.com/byteofhoney/track-applying.git`
3. Open the folder in Android Studio and wait for Gradle sync to finish.
4. Create or choose an emulator (Android 7.0 or newer) or connect a phone with USB debugging.
5. Click Run.

To run the tests: right-click `app/src/test` and choose Run Tests.

## Known limitations

- Data is not saved when the app closes.
- Reminders and notifications are not built yet. The reminder days value is stored but no notification is sent.
- CV versions store a name and note only, not the CV file.
- No login or user accounts as per decision.