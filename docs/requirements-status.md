# Requirements status (Assignment 3)

Status: **Done**, **Partial** or **Not done**.

## Functional requirements

| ID | Requirement | Priority | Status | Note |
|---|---|---|---|---|
| FR1 | Add an application with company, role, date applied, deadline, status and notes | Must | Partial | All fields work except date applied, which is set to today automatically and not typed in |
| FR2 | View all applications in a list | Must | Done | Home list from the database, soonest deadline first |
| FR3 | Open an application to see its details | Must | Done | Detail screen with live data |
| FR4 | Edit an application | Must | Done | Same form, pre-filled; saves to the database |
| FR5 | Delete an application after a confirmation | Must | Done | Confirmation dialog; the reminder is cancelled too |
| FR6 | Set days before the deadline and show a notification then | Must | Done | Arrives around 9 AM, skipped for Offer and Rejected, needs notifications turned on |
| FR7 | Add, edit and delete CV versions | Must | Done | Name and note only, with a delete confirmation |
| FR8 | Link a CV version to an application | Must | Done | Dropdown on the form; shown on Detail |
| FR9 | Search by company or role and filter by status | Should | Done | Live search, status chips and a sort menu |
| FR10 | Set a default reminder time in Settings | Should | Partial | Works for new applications, but resets when the app closes |
| FR11 | Switch light and dark theme with a sun/moon toggle | Should | Partial | Works app-wide, but resets when the app closes |
| FR12 | See a count of applications per status | Should | Done | Calculated from the database, with the next deadline |

## Could features

| Feature | Status | Note |
|---|---|---|
| Sort applications by deadline | Done | Part of the Search screen sort menu (also by company and recently applied) |
| Attach the real CV file to an application | Not done | Planned as a Could feature  |

## Non-functional requirements

| ID | Requirement | Status | Note |
|---|---|---|---|
| NFR1 | The home screen loads in under 3 seconds | Partial | Data is local, so the list appears immediately, but the time has not been measured yet |
| NFR2 | All data stays available with no internet connection | Done | Everything is stored on the device and the app uses no network |
| NFR3 | All touch targets are at least 48 x 48 dp | Done | Buttons, icon buttons, chips and rows are built to 48 dp but not scanned with an accessibility tool yet |
| NFR4 | Text scales with system font size, contrast at least 4.5:1 | Partial | Text uses sp units and contrast was checked in the style guide but only the status badge pills were tuned in dark theme |