# Study Task Manager

Android app for the Storage Project. Demonstrates:

- **Local database:** Room (`tasks` table) — add, edit, delete, complete tasks
- **Local storage:** Jetpack DataStore Preferences — dark mode + default sort order
- **Architecture:** MVVM + Repository pattern, StateFlow, Jetpack Compose, Navigation

## How to run

1. Open the project folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync (first sync downloads Gradle 8.9 and dependencies).
3. Run the `app` configuration on an emulator or device (min SDK 26).

If Gradle sync complains about the wrapper, go to
*Settings → Build, Execution, Deployment → Build Tools → Gradle* and select a
Gradle 8.9+ distribution, then re-sync.

## Project structure

```
app/src/main/java/com/example/studytaskmanager/
├── MainActivity.kt              # entry point, applies theme from DataStore
├── TaskApplication.kt           # manual DI container (db, repository, settings)
├── data/
│   ├── Task.kt                  # Room entity (dueDate/completedAt as epoch millis)
│   ├── Converters.kt            # Priority enum <-> String
│   ├── TaskDao.kt               # SQL queries
│   ├── TaskDatabase.kt          # Room database singleton
│   ├── TaskRepository.kt        # repository pattern
│   └── SettingsDataStore.kt     # Jetpack DataStore (dark mode, sort order)
├── ui/
│   ├── TaskViewModel.kt         # MVVM ViewModel, StateFlow, filter + sort logic
│   ├── navigation/NavGraph.kt   # home / task form / settings routes
│   ├── screens/                 # HomeScreen, AddEditTaskScreen, SettingsScreen
│   └── theme/Theme.kt           # light/dark color schemes
└── util/DateUtils.kt            # epoch millis -> "May 23, 2026"
```

## Notes for the Skill Demonstration

- `Task.completedAt` is intentionally included now so a future Analytics
  feature can compute completions per day without a schema migration.
- The Analytics Dashboard is NOT part of this base app — it is added later
  as the manually-implemented feature (skill: alter AI-generated code).
