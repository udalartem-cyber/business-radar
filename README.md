# БизнесРадар

Native Android application starter built with Kotlin, Jetpack Compose and Material 3.

## Current state

- Compose shell with Feed, Companies, Sources and Settings sections.
- Russian UI, light/dark system palettes and company/source input validation.
- Domain models and interfaces for the monitoring repository and news-agent pipeline.
- WorkManager scheduling helper with network constraints (execution is best-effort and not punctual).
- Firestore ownership rules; client-side news writes are denied until a trusted ingestion path exists.
- No fake companies, sources, news, sentiment or risk results are seeded.

## Firebase setup

This workspace does not include a Firebase project configuration. To enable sign-in and cloud sync:

1. Create/register the Android app using the desired application ID (`ru.bizradar.app`, or update Gradle first).
2. Enable Firebase Authentication with Google and configure the Android signing certificate fingerprints.
3. Add the Firebase Android configuration and Firebase SDK dependencies using the official Firebase BoM.
4. Deploy `firestore.rules` and test them with the Firebase Emulator Suite before production use.
5. Implement authenticated repository operations. Never enable client writes to `news` without deciding how their integrity is protected.

## Agent/backend setup

`NewsAgent` separates fetching, web search and analysis behind interfaces. The app intentionally has no scraping implementation, model identifier, or API secret. Before enabling collection, choose supported sources and a backend/provider with approved access, quotas, timeout/retry limits, canonical URL deduplication, attribution, and retention rules. Client URLs must be revalidated on the server to prevent SSRF; Android-side validation is not a security boundary.

The current worker safely returns failure until authentication and a trusted execution path are wired. WorkManager periodic runs can be delayed by Android and should not be presented as a guaranteed cadence.

## Build

Open the folder in Android Studio with JDK 17+ and Android SDK 35 installed, or run `gradle :app:testDebugUnitTest :app:assembleDebug` where Gradle is available.
