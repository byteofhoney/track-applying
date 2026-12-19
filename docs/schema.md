# Database schema

The app stores everything locally in a Room (SQLite) database named `trackapplying.db`. It has two tables. One CV version can be used by many applications and an application may have no CV.

```mermaid
erDiagram
    CV_VERSIONS |o--o{ APPLICATIONS : "used by"

    CV_VERSIONS {
        long id PK
        string name
        string note
        long updatedAt "epoch day"
    }

    APPLICATIONS {
        long id PK
        string company
        string role
        long deadline "epoch day"
        long dateApplied "epoch day"
        string status
        long cvVersionId FK "nullable"
        int remindDaysBefore
        string notes
    }
```

## Notes

- Dates are stored as a number: the days since 1 January 1970 (`LocalDate.toEpochDay`). A converter turns them back into dates.
- `status` is stored by name: SAVED, APPLIED, INTERVIEW, OFFER or REJECTED.
- `cvVersionId` is a foreign key to `cv_versions.id`. Deleting a CV sets it to empty (`ON DELETE SET NULL`), so the application is kept.
- `remindDaysBefore` is kept between 1 and 14 by the form and again by the repository.
- "Used in N applications" on the CV screen is counted with a query, not stored.
- Reminders are not in the database. They are WorkManager jobs, one per application, named `reminder_<id>`.