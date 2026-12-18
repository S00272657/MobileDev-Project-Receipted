# Receipted

An Android app for keeping track of everyday spending, receipt photos, bills, subscriptions and warranties.

Built for the Mobile App Development module (ATU Sligo) by Dominik Revtak, S00272657.

- **Clickable prototype (Penpot, view only):** [Receipted prototype](https://design.penpot.app/?screen=viewer&file-id=3db45ae8-1dfd-81ce-8008-ffe9e0b3b463&page-id=3db45ae8-1dfd-81ce-8008-ffe9e0b3b464&section=interactions&frame-id=56d00106-55b8-8057-8008-ffeb4b227fb1&index=13)

## What it does

Most people lose receipts they later need for a return or warranty claim, and forget when a bill is due or a free trial turns into a paid subscription. Receipted keeps all of that in one place on your phone.

- **Expenses** with a title, amount, category, date, note and optional warranty end date (add, view, edit, delete)
- **Receipt photos** taken in the app with CameraX, shown on the form, the expense detail screen and the dashboard
- **Monthly budgets per category** with bars that turn amber at 80% and red when over budget
- **Bills and subscriptions** with weekly, monthly or yearly cycles, free trials, a monthly cost total and **Mark as paid**, which logs the payment as an expense and moves the due date on
- **Warranty tracking**: OK, ending soon or expired
- **Coming up** on the dashboard: overdue and upcoming bills, trials ending and warranties ending
- **Scan screen with two sensors**: the light sensor turns the torch on when it's too dark, and the accelerometer locks the capture button until the phone is held steady
- **Daily reminder notification** from a WorkManager background job
- **Settings** to manage categories and budgets and run the reminder check on demand
- Works in **portrait and landscape** (navigation rail and two-column layouts in landscape) and in **light and dark mode**

Everything is stored on the phone. There are no accounts and no internet connection is needed.

## Screenshots

### Dashboard: light, dark and landscape
<p>
  <img src="docs/dashboard-light.png" width="240" alt="Dashboard, light mode">
  <img src="docs/dashboard-dark.png" width="240" alt="Dashboard, dark mode">
</p>
<p>
  <img src="docs/dashboard-landscape-light.png" width="490" alt="Dashboard, landscape, light mode">
  <img src="docs/dashboard-landscape-dark.png" width="490" alt="Dashboard, landscape, dark mode">
</p>

### Bills, expense detail and landscape layouts
<p>
  <img src="docs/bills-dark.png" width="240" alt="Bills and subscriptions, dark mode">
  <img src="docs/detail-dark.png" width="240" alt="Expense detail, dark mode">
  <img src="docs/detail-gallery.png" width="240" alt="Expense detail receipt gallery">
  <img src="docs/photo-fullscreen.png" width="240" alt="Full screen receipt photo">
</p>
<p>
  <img src="docs/add-expense-landscape.png" width="490" alt="Add expense, landscape">
  <img src="docs/detail-landscape.png" width="490" alt="Expense detail, landscape">
</p>

### Scan screen: CameraX and both sensors
<p>
  <img src="docs/scan-portrait.png" width="240" alt="Scan screen with both sensor chips">
  <img src="docs/scan-too-dark.png" width="240" alt="Light sensor: too dark, torch on">
  <img src="docs/scan-hold-steady.png" width="240" alt="Accelerometer: hold steady, capture locked">
  <img src="docs/scan-review.png" width="240" alt="Photo review with Retake and Use photo">
</p>
<p>
  <img src="docs/scan-landscape.png" width="490" alt="Scan screen, landscape">
  <img src="docs/camera-refused.png" width="240" alt="Camera permission refused">
</p>

### Create, read, update, delete
<p>
  <img src="docs/crud-1-create.png" width="190" alt="Create: new expense form">
  <img src="docs/crud-2-list.png" width="190" alt="Read: the expense in the list">
  <img src="docs/crud-3-edited.png" width="190" alt="Update: the edited expense">
  <img src="docs/crud-4-deleteDialog.png" width="190" alt="Delete: confirmation dialog">
  <img src="docs/crud-5-deleted.png" width="190" alt="Delete: the expense is gone">
</p>
<p>
  <img src="docs/category-blocked.png" width="240" alt="A category with expenses can't be deleted">
  <img src="docs/persist-1-close.png" width="240" alt="Closing the app from recent apps">
  <img src="docs/persist-2-reopen.png" width="240" alt="Reopened: the data is still there">
</p>

### Reminders (WorkManager)
<p>
  <img src="docs/notification.png" width="240" alt="Reminders notification">
  <img src="docs/notifications-off.png" width="240" alt="Settings with notifications turned off">
</p>
<img src="docs/background-task.png" width="800" alt="Background Task Inspector showing the daily reminder job">

### Database and tests
<img src="docs/db-inspector.png" width="800" alt="Room database in the Database Inspector">
<img src="docs/tests-unit.png" width="800" alt="70 unit tests passing">
<img src="docs/tests-android.png" width="600" alt="18 instrumented and UI tests passing">

### Design: wireframes and prototype
<p>
  <img src="docs/wire-dashboard.png" width="190" alt="Dashboard wireframe">
  <img src="docs/wire-expenses.png" width="190" alt="Expenses wireframe">
  <img src="docs/wire-add-expense.png" width="190" alt="Add expense wireframe">
  <img src="docs/wire-bills.png" width="190" alt="Bills wireframe">
  <img src="docs/wire-scan.png" width="190" alt="Scan wireframe">
</p>
<img src="docs/penpot-prototype.png" width="800" alt="Penpot clickable prototype">

## Tech used

| Area | What |
| --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (`NavHost`, `NavController`) |
| State | ViewModel + `StateFlow` |
| Database | Room (entities, DAOs, repository) |
| Camera | CameraX (`LifecycleCameraController`), Coil for showing photos |
| Sensors | Android Sensor Framework: light sensor and accelerometer |
| Background work | WorkManager (daily periodic job with a battery constraint) |
| Tests | JUnit, Room in-memory database tests, Compose UI tests |

## Requirements

- Android Studio (recent stable version)
- Android device or emulator running **Android 8.0 (API 26)** or newer. An emulator with API 33+ is recommended so the notification permission can be tested.

## How to build and run

1. Clone the repo:
   ```
   git clone https://github.com/S00272657/MobileDev-Project-Receipted.git
   ```
2. Open the folder in Android Studio and let Gradle sync.
3. Pick an emulator or a connected phone and press **Run**.
4. Allow notifications and the camera when the app asks.

On first launch the database is filled with **demo data** (expenses, bills, subscriptions and warranties in every state), with dates worked out from today, so every screen has something to show straight away. To start fresh, uninstall the app and run it again.

**Tips:** test the sensors with the emulator's **⋯ → Virtual sensors** (Light below 15 lux, or move the Device Pose). Run the reminder job straight away from **Settings → Run reminder check now**.

## Running the tests

| Tests | Where | How to run |
| --- | --- | --- |
| 70 unit tests (validation, dates, budgets, reminders, sensor rules) | `app/src/test` | Right-click the `test` folder → **Run Tests**, or `./gradlew test` |
| 11 Room database tests + 7 Compose UI tests | `app/src/androidTest` | Start an emulator, right-click the `androidTest` folder → **Run Tests**, or `./gradlew connectedAndroidTest` |

Note: running the instrumented tests reinstalls the app, so any data you added yourself is wiped and the demo data comes back.

## Permissions

- **Camera** for receipt photos, and **notifications** (Android 13+) for reminders. The app still works if either is refused.
