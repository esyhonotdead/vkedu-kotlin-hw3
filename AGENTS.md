# Repository Guidelines

## Project Structure & Module Organization

This repository contains a single Android app, `:app`, built with Kotlin and Jetpack Compose. App
code lives under `app/src/main/java/com/vasko/vastur/`. Keep screens, ViewModels, and themes in
`presentation/`, route models and repository interfaces in `domain/`, and Retrofit APIs and
repository implementations in `data/`.

Put Android resources such as strings, icons, and bundled fonts in `app/src/main/res/`. Keep local
JVM tests under `app/src/test/java/` and device tests under `app/src/androidTest/java/`. Manage
dependency versions in `gradle/libs.versions.toml`.

## Backend Integration

`data/remote/RoutesClient.kt` sets the emulator base URL to `https://10.0.2.2:8080/`. When changing
`RoutesApi.kt` or route models, check endpoint paths, query parameters, and JSON fields against
the [backend’s develop branch](https://github.com/esyhonotdead/vkedu-kotlin-hw3-back/tree/develop).
Update `RoutesEndpointsTest` to cover contract changes.

## Build, Test, and Development Commands

Open the repository in Android Studio and sync Gradle. The project compiles against Android SDK 37
and requests Java 25 for the Gradle daemon. Use an emulator or device running API 31 or later.

Run these commands from the repository root. On macOS or Linux, replace `.\gradlew.bat` with
`./gradlew`.

- `.\gradlew.bat :app:assembleDebug` builds the debug APK.
- `.\gradlew.bat :app:installDebug` installs it on a connected device or emulator. Launch the app
  from the device or use Android Studio’s Run action.
- `.\gradlew.bat :app:testDebugUnitTest` runs the local JVM tests.
- `.\gradlew.bat :app:connectedDebugAndroidTest` runs instrumented tests on a connected target when
  those tests are present.
- `.\gradlew.bat :app:lintDebug` runs Android Lint for the debug variant.

## Coding Style & Naming Conventions

Follow Kotlin conventions with four-space indentation, `PascalCase` for types and UI composables,
and `camelCase` for functions and properties. Use `lower_snake_case` for Android resource names,
such as `unbounded_semi_bold.ttf`.

## Testing Guidelines

Use JUnit 4 for local tests. Mirror the production package, name classes `*Test`, and use
descriptive method names such as `search_omitsBlankFilters`. Follow `RoutesEndpointsTest` for HTTP
checks using stubbed responses. No coverage threshold is configured.

## Commit & Pull Request Guidelines

Follow Gitflow. Branch from `develop` for regular work (for example, `feature/route-search`) and
target `develop` in pull requests. Cut `release/*` branches from `develop` and `hotfix/*` branches
from `master`. Merge completed releases and hotfixes into both `master` and `develop`.

Use short, imperative commit subjects such as `Validate route search filters`. In pull requests,
summarize behavior changes, list the checks you ran, link any relevant issue, and include
screenshots for visible UI changes.


## Navigation
`MainActivity` hosts `AppNavHost` in `presentation/navigation`. `AppRoutes.HOME` is the start destination and currently opens `HomeScreen`.
- Add a unique stable route to `AppRoutes` and a `composable(route)` entry in `AppNavHost` for each new screen.
- Keep navigation decisions in the host; expose navigation as callbacks from screens rather than passing `NavController` into screen UI.
- Use `navController.navigate(AppRoutes.DESTINATION)` for forward navigation and `navController.popBackStack()` for back navigation. Define typed navigation arguments when needed and avoid passing large objects.
- Do not add placeholder screen UI solely for navigation. When adding a real screen, register it in the graph and add tests for the relevant navigation flow.
