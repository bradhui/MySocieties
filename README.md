# MySocieties
Software Engineering Coursework

## Testing

This project includes Espresso UI tests for Android.

### Running Tests

To run the instrumentation tests on a connected device or emulator:

```bash
./gradlew connectedAndroidTest
```

To run unit tests (no device required):

```bash
./gradlew test
```

### Running the App

To build and install the app on a connected device/emulator:

```bash
./gradlew installDebug
```

Then launch the app from the device/emulator by tapping the MySocieties icon.

### Test Structure

- **AuthActivityTest**: Tests the authentication flow, including login and register fragments.
- **MainActivityTest**: Tests the main app navigation between different fragments via bottom navigation.

### Dependencies

The following dependencies have been added for testing:

- Espresso Core
- Espresso Contrib (for RecyclerView actions)
- Fragment Testing (for testing fragments)

These are included in `app/build.gradle.kts` under `androidTestImplementation`.
