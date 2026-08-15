# Nangdia

A modern Android movie & TV series discovery app built with Jetpack Compose. Nangdia helps you explore films, series, ratings, and upcoming releases — powered by [TMDB](https://www.themoviedb.org/) and [MDBList](https://mdblist.com/).

## Features

- **Home** — Browse trending movies and TV series with ratings displayed on each card.
- **Search** — Quick and advanced search with filters by genre, rating, and year.
- **Detail Pages** — Rich metadata including Rotten Tomatoes scores, streaming schedule, external links (MDBList, Rotten Tomatoes), and "More Like This" recommendations.
- **Persons** — View cast and crew, explore actor filmography.
- **Series** — Episode and season details for TV shows.
- **Calendar** — Interactive release calendar for upcoming movies and episodes.
- **Lists** — Browse trending curated lists from the MDBList community.
- **Profile & Settings** — UI customization with dark mode and compact layout toggles.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM + Clean Architecture |
| Dependency Injection | Hilt |
| Networking | Retrofit + OkHttp |
| Serialization | Kotlinx Serialization |
| Build | Gradle (KSP) |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 34 (Android 14) |

## Project Structure

```
nangdia/
├── app/                  # Main application module
├── build.gradle.kts      # Root build configuration
├── settings.gradle.kts   # Project settings
├── gradle/               # Gradle wrapper & version catalog
├── di/                   # Dependency injection modules (shared)
├── docs/                 # API documentation (OpenAPI/Blueprint)
└── keystore/             # Signing keys (not committed)
```

## Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/allababbot/nangdia.git
   cd nangdia
   ```

2. Create a `local.properties` file in the root directory with your API keys:
   ```properties
   sdk.dir=/path/to/your/Android/Sdk
   mdblist.api.key=YOUR_MDBLIST_API_KEY
   tmdb.api.key=YOUR_TMDB_API_KEY
   release.store.file=keystore/release-test.jks
   release.store.password=YOUR_STORE_PASSWORD
   release.key.alias=YOUR_KEY_ALIAS
   release.key.password=YOUR_KEY_PASSWORD
   ```

3. Open the project in Android Studio or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ```

## Preferences

Two user preferences are available in **Settings** (gear icon on the Home screen), persisted in a SharedPreferences file named `nangdia_preferences`:

| Preference | Preference key | Effect |
|------------|----------------|--------|
| Dark Mode | `dark_mode_enabled` | Switches the app between the light and dark Material color schemes. |
| Compact Layout | `compact_layout_enabled` | Reduces paddings, gaps, and card sizes so more content fits per screen. |

### How they work

Both preferences live in [`ThemeSettings`](app/src/main/java/com/arisman/nangdia/ui/theme/ThemeSettings.kt), a Hilt `@Singleton` that wraps SharedPreferences with Compose `mutableStateOf`. Because the values are Compose state, anything that reads them recomposes when they change — no manual refresh or screen relaunch required.

- **Dark Mode** — `MainActivity` reads `ThemeSettings.isDarkMode` and passes it to `PilemTheme(darkTheme = …)`, so the entire app switches theme instantly.
- **Compact Layout** — `MainActivity` provides `ThemeSettings.isCompactLayout` through the [`LocalCompactLayout`](app/src/main/java/com/arisman/nangdia/ui/theme/CompactLayout.kt) composition local. Screens replace hardcoded spacing with the `CompactSpacing` helpers (e.g. `CompactSpacing.screenPadding`, `CompactSpacing.sectionGap`), which return the compact or standard value depending on the local. The setting is applied across all screens: Home, Search, Detail, Calendar, Lists, Watchlist, and Person Detail.

When adding a new screen, prefer `CompactSpacing.*` over hardcoded `16.dp` / `24.dp` values so the compact preference keeps working out of the box.

## API Keys

This project requires API keys from:
- [TMDB](https://www.themoviedb.org/settings/api) — for movie/TV metadata
- [MDBList](https://mdblist.com/) — for ratings and external links

### MDBList List Dependencies

The **Home** feed uses lists from MDBList user [`snoak`](https://mdblist.com/lists/snoak/), hardcoded in [`HomeFeedRepositoryImpl.kt`](app/src/main/java/com/arisman/nangdia/data/repository/HomeFeedRepositoryImpl.kt):

| Page | List Slug |
|------|-----------|
| Popular Movies | `todays-most-popular-movies` |
| Popular TV Shows | `trakt-s-trending-shows` |

If a list is deleted or renamed by its owner, the Home screen will show a **404** error. Check list availability by visiting:

```
https://mdblist.com/lists/snoak/{slug}
```

## Security Notes

- **API keys are embedded in the APK.** Both the MDBList and TMDB keys are compiled into `BuildConfig` and shipped with the app. This is standard for client-side apps but means anyone who decompiles the APK can extract the keys. In particular, **MDBList keys are account-scoped and meant to be kept server-side** — if this app is ever distributed publicly, move MDBList calls behind a small backend proxy instead of shipping the key in the client.
- **Never commit `local.properties` or the release keystore.** Both are gitignored; the keystore directory (`keystore/`) is also excluded.
- Release builds currently ship with R8 minification disabled, which makes the APK easier to reverse-engineer. Enable `isMinifyEnabled = true` (with the matching ProGuard rules) before distributing.

## License

This project is for personal/educational use. Please respect the terms of service of TMDB and MDBList when using this app.
