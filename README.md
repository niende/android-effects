# Android Effects

Decorations for native Android apps with Jetpack Compose and Material 3. They use the colors of the app, need no permissions and no other libraries than Compose and Lifecycle.

- **Glow:** faint colors in both upper corners of the screen.
- **Seasonal effects:** snow in winter, fireworks at New Year, eggs and a bunny at Easter. They depend only on the date of the device and rest in battery saver and without system animations.

## Usage

Add the repository as a submodule. The app then decides which version it uses.

```bash
git submodule add ../android-effects.git android-effects
```

The relative address works if both repositories have the same owner. Include the module in `settings.gradle.kts`:

```kotlin
include(":effects")
project(":effects").projectDir = file("android-effects/effects")
```

The root `build.gradle.kts` of the app has to list the plugins `com.android.library` and `org.jetbrains.kotlin.plugin.compose` with `apply false`. Then add `implementation(project(":effects"))` to the app.

Draw both behind the content:

```kotlin
Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
    Box(if (settings.glow) Modifier.glow() else Modifier) {
        if (settings.seasonalEffects) SeasonalEffects(visible = isMainScreen, modifier = Modifier.matchParentSize())
        // Screens with a transparent background
    }
}
```

The switches and their texts belong to the app.

## Building

Requires JDK 21 and the Android SDK with platform 37.2.

```bash
./gradlew :effects:testDebugUnitTest :effects:lintDebug
```

## License

Copyright 2026 niende. Licensed under the [Apache License 2.0](LICENSE).
