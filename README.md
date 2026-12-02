# Spendly — Expense Tracker

An offline-first Android expense tracker built with Kotlin and Jetpack Compose.

Website: <https://debashis-1987.github.io/spendly/> · Privacy policy: <https://debashis-1987.github.io/spendly/privacy-policy.html>

## Features

- Log expenses with amount, category, date, and an optional note
- Monthly overview with budget progress and day-by-day transaction list
- Swipe to delete with undo
- Insights: six-month bar chart and per-category breakdown
- Currency selection (INR, USD, EUR, GBP) and monthly budget
- Local SQLite storage + DataStore settings — nothing leaves the device
- Material 3 light/dark theme with edge-to-edge layout
- Responsive landscape layout: summary panel beside the expense list

## Toolchain

| Component | Version |
| --- | --- |
| Android Gradle Plugin | 9.5.3 (built-in Kotlin) |
| Kotlin / Compose compiler | 2.5.0 |
| Compose BOM | 2026.11.01 |
| compileSdk | 37.1 |
| minSdk | 26 |
| targetSdk | 37 |
| JDK | 17+ (Android Studio JBR recommended) |

`local.properties` points at the SDK; adjust if your SDK lives elsewhere.

## Build

```bash
# Debug APK
./gradlew :app:assembleDebug

# Unit tests
./gradlew :app:testDebugUnitTest

# Instrumented Compose UI tests (needs a running emulator or device)
./gradlew :app:connectedDebugAndroidTest

# Lint
./gradlew :app:lintDebug

# Release app bundle for Play
./gradlew :app:bundleRelease
```

The release bundle is written to `app/build/outputs/bundle/release/app-release.aab`.

## Signing

An upload keystore was generated for this project:

- Keystore: `app/upload-keystore.jks`
- Credentials: `keystore.properties` (git-ignored)

**Back up both files and the password somewhere safe.** If you lose the upload key, you cannot publish updates to the same Play listing without a key reset request. Never commit either file.

The release build config in `app/build.gradle.kts` reads `keystore.properties` automatically; if the file is missing, release builds are unsigned.

## Publishing checklist (Play Console)

1. Create the app with package name `com.debas.spendly` (rename `applicationId` and `namespace` before your first upload if you want a different identity).
2. Upload `app-release.aab` under **Testing → Internal testing** first.
3. Complete **App content** using the answers in `play-assets/listing.md`: ads (none), content rating, target audience, financial features (none), data safety (no data collected or shared; expenses stay on-device).
4. Add the store listing using `play-assets/` and publish the privacy policy in `docs/`.
5. New personal developer accounts must run a closed test with the number of testers and days Play Console currently requires before production access is granted — check the exact requirement shown in your account.
6. Roll out to production after review.

## Play listing assets

```
play-assets/
├── icon-512.png                  512×512, 32-bit PNG
├── feature-graphic-1024x500.png  1024×500 PNG
├── listing.md                    Titles, descriptions, declarations
└── screenshots/                  1080×1920 (9:16)
    ├── 01-home.png
    ├── 02-insights.png
    ├── 03-add-expense.png
    └── 04-settings.png
```

`docs/privacy-policy.html` is a self-contained policy page hosted at
<https://debashis-1987.github.io/spendly/privacy-policy.html>. Its contact email
is `b62790497@gmail.com`; update it there and in `play-assets/listing.md` if it
changes. The screenshots use demo data captured from the app.

## Website

The product site lives in `docs/` and is served by GitHub Pages:

```
docs/
├── index.html            # Landing page
├── privacy-policy.html   # Privacy policy
└── assets/               # Icon, social image, raw app screenshots
```

Push to `master` and Pages redeploys from the `/docs` folder automatically.
The site has no external dependencies; fonts, styles, and scripts are local.

## Versioning

Update in `app/build.gradle.kts` for every Play upload:

```kotlin
versionCode = 2        // must increase every upload
versionName = "1.0.1"  // user-visible version
```

## Project layout

```
app/src/main/java/com/debas/spendly/
├── MainActivity.kt            # Entry point, edge-to-edge Compose host
├── SpendlyApplication.kt      # App container (repositories)
├── data/                      # Expense model, SQLite database, repositories
├── ui/
│   ├── AppRoot.kt             # Navigation + bottom bar
│   ├── MainViewModel.kt       # Shared state and write operations
│   ├── home/                  # Monthly overview and expense list
│   ├── edit/                  # Add/edit/delete expense
│   ├── stats/                 # Charts and category breakdown
│   ├── settings/              # Currency and budget
│   ├── components/            # Shared Compose building blocks
│   └── theme/                 # Color scheme and typography
└── util/                      # Money formatting, dates, summaries
```

Unit tests cover money parsing/formatting and monthly aggregation. Instrumented
Compose tests cover adding an expense, setting a budget, opening Insights, and
opening the date picker.

## Notes

- Amounts are stored as integer minor units (paise/cents) to avoid floating-point rounding.
- No network permission is declared; the app is fully offline.
- Backups are enabled via `android:allowBackup`, so Android may include the database in device backups.
