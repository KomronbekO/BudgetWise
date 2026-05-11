# BudgetWise

A personal expense tracker for university students and young professionals. Built for the CN6036 *Advanced Topics in Mobile Applications* coursework.

## Tech stack

- Kotlin · Jetpack Compose · Material 3
- MVVM + Repository pattern
- Firebase Auth (email/password)
- Cloud Firestore (real-time persistence)
- ML Kit Text Recognition (on-device receipt OCR)
- CameraX (receipt capture)
- Coroutines + Flow

## Features

- Email/password sign up and sign in
- Add, view, edit, and delete expenses (full CRUD)
- Real-time list that updates instantly across devices
- Receipt scanning: take a photo, OCR pre-fills the amount and date
- Monthly dashboard with donut chart and top expenses
- Material 3 theming, dark mode, dynamic colour on Android 12+

## Project structure

```
app/src/main/java/com/example/budgetwise/
├── BudgetWiseApp.kt              Application class - inits Firebase
├── MainActivity.kt               Single activity, Compose host
├── ui/
│   ├── theme/                    Material 3 colors, typography, theme
│   ├── components/               Reusable composables, donut chart
│   ├── auth/                     Login, sign-up screens + AuthViewModel
│   ├── transactions/             List, add/edit, receipt scan + TransactionViewModel
│   ├── dashboard/                DashboardScreen + DashboardViewModel
│   ├── settings/                 SettingsScreen
│   └── navigation/               AppNavGraph - all routes in one place
├── data/
│   ├── model/                    Transaction, Category, UiState
│   ├── repository/               AuthRepository, TransactionRepository
│   └── remote/                   FirebaseAuthSource, FirestoreSource, MlKitOcrSource
├── util/                         Formatters, ReceiptParser
└── di/                           ServiceLocator (manual DI)
```

## Setup

### 1. Clone

```bash
git clone <your-repo-url>
cd BudgetWise
```

### 2. Create a Firebase project

1. Go to https://console.firebase.google.com
2. Create a new project (e.g. "BudgetWise")
3. Add an Android app with package name `com.example.budgetwise`
4. Download the generated `google-services.json`
5. Place it at `app/google-services.json` (replace the `.example` file)

### 3. Enable the Firebase services

In the Firebase console for your project:

- **Authentication** -> Sign-in method -> enable **Email/Password**
- **Firestore Database** -> Create database -> Start in production mode
- **Firestore Rules** -> paste:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

### 4. Build and run

Open the project in Android Studio (Iguana or later). Sync Gradle, then Run on a device or emulator with Google Play Services. Minimum SDK is 24 (Android 7.0).

```bash
./gradlew assembleDebug
```

## CRUD reference (for the coursework report)

| Op     | UI                                     | Repository call         | Firestore call                   |
|--------|----------------------------------------|-------------------------|----------------------------------|
| Create | "+" FAB -> AddEditTransactionScreen    | `repo.add(txn)`         | `collection.add(txn)`            |
| Read   | TransactionListScreen / DashboardScreen| `repo.observeAll()`     | `collection.snapshots()` listener|
| Update | Tap row -> AddEditTransactionScreen    | `repo.update(txn)`      | `document(id).set(txn)`          |
| Delete | Edit screen -> delete icon (confirm)   | `repo.delete(id)`       | `document(id).delete()`          |

## Third-party services

- **ML Kit Text Recognition** - on-device OCR of receipt photos
- **Firebase Authentication** - email/password sign-in
- **Cloud Firestore** - persistent storage with real-time sync

## Screenshots

Replace these placeholders with real screenshots for the coursework report.

- Login / Sign-up
- Dashboard (donut chart, monthly total)
- Transactions list
- Add/Edit transaction
- Receipt scanner (camera preview)
- Receipt scan result pre-filling the form

## Author

Student name and ID to be filled in for submission.
