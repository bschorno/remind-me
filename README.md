<img src="art/app-icon.svg" alt="Remind Me app icon" width="96" height="96">

# Remind Me

An Android app for tasks that come back. Give a task a due date, an icon and a repeat period,
and Remind Me sends a notification when it's due. Completing a repeating task schedules the
next one, counted from the day you completed it.

## Features

- **Tasks** with a title, description, category, priority (low, medium, high) and one of 12 icons.
- **Due dates and reminders.** A notification arrives at the due time, with *Mark complete* and
  *Snooze 15 min* actions.
- **Repeating tasks:** daily, weekly, monthly or yearly, or every N of those ("every 3 days").
  The next due date counts from the day you complete the task, so finishing early or late
  restarts the period.
- **Repeat daily until done.** An optional setting per task: once it's overdue, the reminder
  comes back every day at its due time until you complete it.
- **Reliable alarms.** Exact alarms when the permission is granted. Reminders are re-armed
  after a reboot, an app update, a clock or time zone change, or a force-stop, and reminders
  missed while the phone was off are posted after it boots.
- **Search and filters** by text, status (all, pending, completed) and category, with sorting by
  due date, priority, title or date created.
- **Adaptive layout.** One pane on phones, list and detail side by side on tablets and foldables.
- **Light and dark mode**, following the system setting.

## Design

The UI follows *Personal Style*, the design system shared by all my apps: warm firn and gneiss
surfaces, alpenglow copper for the one main action, glacier slate for information, hairline
borders, small radii, and Chivo / Chivo Mono type. The tokens live in
[`ui/theme`](app/src/main/java/com/bschorno/remind_me/ui/theme) and the shared components in
[`PersonalStyleComponents.kt`](app/src/main/java/com/bschorno/remind_me/ui/components/PersonalStyleComponents.kt).
Icons are [Lucide](https://lucide.dev).

The app icon is drawn from the design system's icon kit: a firn bell with a copper clapper on a
gneiss ground. [`art/app-icon.svg`](art/app-icon.svg) is the master. The adaptive icon XMLs
use the same coordinates, and `IconGeneratorTest` renders the legacy PNGs and the Play Store
image from it.

## Tech stack

- Kotlin, Jetpack Compose, Material 3 and Material 3 Adaptive (list-detail layout)
- Room for storage, with exported schemas and tested migrations
- AlarmManager and NotificationManager for reminders
- ViewModel, StateFlow and coroutines

Requires Android 7.0 (API 24) or later. Targets API 35, compiles against API 37.

## Building

Open the project in Android Studio, or use Gradle from the command line:

```sh
./gradlew :app:assembleDebug           # debug APK in app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest       # unit tests
./gradlew :app:connectedDebugAndroidTest   # instrumented tests (database migrations), needs a device
```

### Release builds

Release builds are signed with a key read from `keystore.properties`, which is git-ignored.
Copy [`keystore.properties.example`](keystore.properties.example), fill it in, then run:

```sh
./gradlew :app:assembleRelease
```

Without `keystore.properties`, the release APK is built unsigned.

### Changing the database

Schema changes need a migration. The steps are in
[`Migrations.kt`](app/src/main/java/com/bschorno/remind_me/data/local/Migrations.kt): bump the
version, commit the exported schema in `app/schemas/`, add the migration and run
`MigrationTest`.

### Regenerating the launcher PNGs

After changing the icon geometry, run:

```sh
./gradlew :app:testDebugUnitTest --tests "*IconGeneratorTest*"
```

## Permissions

| Permission | Why |
| --- | --- |
| `POST_NOTIFICATIONS` | Show reminders (asked for on Android 13+). |
| `SCHEDULE_EXACT_ALARM` | Deliver reminders on the minute. Without it, reminders can arrive a few minutes late. |
| `RECEIVE_BOOT_COMPLETED` | Re-arm reminders after a reboot. |
| `VIBRATE` | Vibrate for reminders. |

## License

The code is released under the [MIT License](LICENSE).

Bundled third-party assets keep their own licences, which are included in
[`app/src/main/assets/licenses`](app/src/main/assets/licenses):

- Chivo and Chivo Mono fonts: SIL Open Font License 1.1
- Lucide icons: ISC License
