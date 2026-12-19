# Screen flow

Start screen: **Home**. Main navigation: drawer menu (hamburger icon), plus a back arrow on inner screens.
Dashed boxes are pop up dialogs, not separate screens. Tapping a deadline reminder notification opens that application's Detail screen.

```mermaid
flowchart LR
    LAUNCH(("App launch"))
    NOTIF("Deadline reminder notification")

    HOME("Home (application list)")
    DRAWER("Drawer menu")
    SEARCH("Search and filter")
    DETAIL("Application detail")
    ADDEDIT("Add / Edit application")
    DELCONF["Delete confirmation"]
    CVS("CV versions (Documents)")
    CVDIALOG["Add / Edit CV"]
    CVDEL["Delete CV confirmation"]
    STATS("Statistics")
    SETTINGS("Settings")

    LAUNCH --> HOME

    HOME -->|"tap hamburger icon"| DRAWER
    DRAWER -->|"tap Home"| HOME
    DRAWER -->|"tap outside to close"| HOME
    DRAWER -->|"tap Documents (CVs)"| CVS
    DRAWER -->|"tap Statistics"| STATS
    DRAWER -->|"tap Settings"| SETTINGS

    HOME -->|"tap + button"| ADDEDIT
    HOME -->|"tap an application card"| DETAIL
    HOME -->|"tap search icon"| SEARCH

    SEARCH -->|"tap a result card"| DETAIL
    SEARCH -->|"tap back"| HOME

    DETAIL -->|"tap Edit (form pre-filled)"| ADDEDIT
    DETAIL -->|"tap Delete"| DELCONF
    DETAIL -->|"tap back (opened from Home)"| HOME
    DETAIL -->|"tap back (opened from Search)"| SEARCH

    DELCONF -->|"tap Delete (confirm)"| HOME
    DELCONF -->|"tap Cancel"| DETAIL

    ADDEDIT -->|"tap Save"| HOME
    ADDEDIT -->|"tap back (opened from Home)"| HOME
    ADDEDIT -->|"tap back (opened from Detail)"| DETAIL

    CVS -->|"tap + or Edit"| CVDIALOG
    CVDIALOG -->|"tap Save or Cancel"| CVS
    CVS -->|"tap Delete"| CVDEL
    CVDEL -->|"tap Delete or Cancel"| CVS
    CVS -->|"tap back"| HOME

    STATS -->|"tap back"| HOME
    SETTINGS -->|"tap back"| HOME

    NOTIF -.->|"tap notification "| DETAIL

    classDef startScreen fill:#F4C6CF,stroke:#1F2A44,color:#1F2A44,font-weight:bold
    classDef screen fill:#1F2A44,stroke:#1F2A44,color:#FFFFFF
    classDef dialog fill:#E9EBEF,stroke:#1F2A44,color:#1F2A44,stroke-dasharray:5 5
    classDef notif fill:#FFFFFF,stroke:#1F2A44,color:#1F2A44,stroke-dasharray:5 5
    classDef launch fill:#E9EBEF,stroke:#1F2A44,color:#1F2A44

    class HOME startScreen
    class DRAWER,SEARCH,DETAIL,ADDEDIT,CVS,STATS,SETTINGS screen
    class DELCONF,CVDIALOG,CVDEL dialog
    class NOTIF notif
    class LAUNCH launch
```