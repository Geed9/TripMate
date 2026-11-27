# TripMate

Android trip planner. Kotlin, Jetpack Compose, Material 3, MVVM, Room, Navigation.

## Run
Open this folder in Android Studio, sync Gradle, run on an emulator.

## Team areas
- Member 1: Home, Trip Manager, theme, shared components, Room base, navigation
- Member 2: Add/Edit Activity, Budget/Stats
- Member 3: Itinerary, Activity Detail

## How to add your screen
1. Replace your `PlaceholderScreen(...)` in `ui/navigation/TripMateNavGraph.kt`.
2. Put your screen and ViewModel in `ui/screens/<your-feature>/`. Copy the `Factory` pattern from `HomeViewModel`.
3. Add new queries at the end of `ActivityDao.kt` and `TripMateRepository.kt`.
4. If you change an entity, bump the database version in `AppDatabase.kt` and reinstall the app.
5. Work on your own branch and open a pull request into `main`.
