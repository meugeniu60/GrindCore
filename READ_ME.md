# GrindCore Project Structure

GrindCore is a single-module Android app built with Kotlin, Jetpack Compose, Room, DataStore, WorkManager, Navigation Compose, and Hilt.

## Root Layout

- `settings.gradle.kts` declares the `GrindCore` root project and includes the `:app` module.
- `build.gradle.kts` contains root Gradle configuration.
- `gradle/libs.versions.toml` centralizes dependency and plugin versions.
- `app/build.gradle.kts` configures the Android application module, Compose, Hilt, Room kapt, SDK versions, and test dependencies.
- `app/schemas/` contains exported Room database schemas. Keep this updated when Room schema changes are made.

## Application Entry Points

- `app/src/main/java/com/neverland/grindcore/GrindCoreApplication.kt`
  - Hilt application class.
- `app/src/main/java/com/neverland/grindcore/MainActivity.kt`
  - Main Compose host.
  - Sets up `GrindCoreTheme`, the `NavHost`, top-level routes, and the active practice dialog.
- `app/src/main/AndroidManifest.xml`
  - Declares permissions, `MainActivity`, the foreground practice service, and the accessibility service.

## Package Overview

All main Kotlin code lives under:

`app/src/main/java/com/neverland/grindcore/`

### `domain/`

Pure app model and business logic.

- `Models.kt`
  - Domain models such as `Skill`, `Subskill`, `PracticeSession`, `FocusSettings`, and app enums.
- `LevelCalculator.kt`
  - Calculates visible levels and progress toward the next level.
  - This is where level milestone thresholds are defined.

### `data/local/`

Room persistence layer.

- `Entities.kt`
  - Room table entities.
- `Relations.kt`
  - Room relation and aggregate projection models.
- `GrindCoreDao.kt`
  - Database queries for skills, subskills, sessions, reminders, and aggregate volume.
- `GrindCoreDatabase.kt`
  - Room database definition.
- `Mappers.kt`
  - Converts between Room entities and domain models.
- `Converters.kt`
  - Room type converters.

### `data/repository/`

Repository layer used by view models.

- `SkillRepository.kt`
  - Observes and saves skills/subskills, including aggregate practice totals.
- `SessionRepository.kt`
  - Records and observes practice sessions.
- `SettingsRepository.kt`
  - Wraps app settings persistence.
- `AppRepository.kt`
  - Lists installed apps for focus/blocking settings.

### `data/preferences/`

DataStore-backed app settings.

- `SettingsDataStore.kt`
  - Stores sorting, backup, and related global settings.

### `ui/`

Compose UI and view models.

- `ui/screens/Screens.kt`
  - Main screen composables for home, edit skill, practice dialog, history, settings, dialogs, cards, and custom controls.
- `ui/viewmodel/`
  - `HomeViewModel.kt`: home screen state, sorting, skill/subskill actions.
  - `EditSkillViewModel.kt`: skill editing state and persistence.
  - `PracticeViewModel.kt`: active practice session state, timer, score, finish/cancel flow.
  - `HistoryViewModel.kt`: history screen sessions, metrics, manual entries.
- `ui/theme/`
  - Compose theme, colors, and typography.
- `ui/components/` and `ui/navigation/`
  - Reserved for reusable UI/navigation structure as the app grows.

### `focus/`

Focus mode and active-practice system integration.

- `ActivePracticeStore.kt`
  - DataStore state for the active practice session used outside the UI.
- `FocusController.kt`
  - Starts/stops focus-related services and active practice state.
- `PracticeForegroundService.kt`
  - Foreground notification while practice is active.
- `GrindCoreAccessibilityService.kt`
  - Accessibility service used for focus/blocking behavior.
- `ReminderWorker.kt`
  - WorkManager worker for reminder delivery.

### `backup/`

Backup abstractions and offline implementation.

- `BackupModels.kt`
  - Backup interfaces and data models.
- `OfflineBackupRepository.kt`
  - Local encrypted export/import implementation.

### `di/`

Hilt dependency injection.

- `AppModule.kt`
  - Provides Room database and DAO.
  - Contains database migrations.
- `BackupModule.kt`
  - Binds the backup repository implementation.

## Navigation

Navigation is configured in `MainActivity.kt` with Navigation Compose.

Current routes include:

- `home`
- `edit/{skillId}`
- `history/{skillId}?subskillId={subskillId}`
- `settings`

The active practice UI is not a navigation destination. It is shown as an overlay dialog when `PracticeViewModel.state.skill != null`.

## Data Flow

The typical flow is:

1. UI composables render state from view models.
2. View models call repositories.
3. Repositories read/write Room or DataStore.
4. Room/DataStore flows emit updates.
5. View models expose updated UI state.
6. Compose recomposes the screen.

For practice sessions:

1. `HomeScreen` starts a practice through `PracticeViewModel.start(...)`.
2. `PracticeDialog` shows timer, score, notes, and finish controls.
3. `PracticeViewModel.finish()` records a `PracticeSession` through `SessionRepository`.
4. Session totals flow back through `SkillRepository` and update levels/progress.

## Build And Verification

Common commands from the project root:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat :app:compileDebugKotlin
```

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat :app:assembleDebug
```

## Notes For Future Changes

- Keep domain calculations in `domain/`, especially level and milestone logic.
- Keep persistence-specific models in `data/local/`; convert them to domain models in `Mappers.kt`.
- Prefer adding repository methods rather than calling DAOs directly from view models.
- When changing Room entities, add a migration in `di/AppModule.kt` and update exported schemas.
- `Screens.kt` currently contains many composables. If UI continues growing, split stable areas into separate files under `ui/screens/` or `ui/components/`.
