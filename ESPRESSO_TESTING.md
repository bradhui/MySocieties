# Espresso UI Testing — MySocieties

This document is a complete guide for running the Espresso UI tests on the
`feature/espresso-tests` branch.

---

## What is Espresso?

Espresso is Android's official **UI testing framework**. Unlike unit tests
(which run on your laptop and test logic in isolation), Espresso tests run on
a **real Android device or emulator** and simulate actual user interactions:
tapping buttons, typing text, scrolling, and checking what's on screen.

---

## Test Files Overview

| File | Fragment Tested | No. of Tests |
|---|---|---|
| `LoginFragmentTest.kt` | Login screen | 3 |
| `RegisterFragmentTest.kt` | Register screen | 8 |
| `AddEventFragmentTest.kt` | Add Event screen | 2 |
| `EspressoTestUtils.kt` | Shared helper | — |

**Total: 13 UI tests**

All tests are in:
`app/src/androidTest/java/com/mysocieties/mysocieties/`

---

## Before You Run: One-Time Setup

### Step 1 — Set up a Firebase test account (AddEventFragmentTest only)

The `AddEventFragmentTest` needs a real logged-in user to access `MainActivity`.

1. Open [Firebase Console](https://console.firebase.google.com)
2. Select your MySocieties project
3. Go to **Authentication → Users → Add User**
4. Create an account:
   - Email: `testuser@mysocieties.com`
   - Password: `TestPass123!`
5. Open `AddEventFragmentTest.kt` and confirm or update:
   ```kotlin
   const val TEST_EMAIL = "testuser@mysocieties.com"
   const val TEST_PASSWORD = "TestPass123!"
   ```

> `LoginFragmentTest` and `RegisterFragmentTest` do NOT need this.
> They only test validation before any Firebase call is made.

### Step 2 — Add inline errors to AddEventFragment

Currently `AddEventFragment` / `AddEventViewModel` does not set inline `.error`
on the EditText fields — it only has the `validateInput()` method which returns
an enum. You need to wire that up in `AddEventFragment.kt`.

In `AddEventFragment.kt`, inside the `addButton.setOnClickListener`, add:
```kotlin
addButton.setOnClickListener {
    val result = viewModel.validateInput(
        eventNameEditText.text.toString().trim(),
        locationEditText.text.toString().trim(),
        dateEditText.text.toString().trim(),
        timeEditText.text.toString().trim(),
        selectedSocietyId
    )
    when (result) {
        AddEventViewModel.ValidationResult.EventNameRequired ->
            eventNameEditText.error = "Event name is required"
        AddEventViewModel.ValidationResult.LocationRequired ->
            locationEditText.error = "Location is required"
        AddEventViewModel.ValidationResult.SocietyRequired ->
            Toast.makeText(requireContext(), "Please select a society", Toast.LENGTH_SHORT).show()
        AddEventViewModel.ValidationResult.DateRequired ->
            dateEditText.error = "Date is required"
        AddEventViewModel.ValidationResult.TimeRequired ->
            timeEditText.error = "Time is required"
        AddEventViewModel.ValidationResult.Valid -> {
            // proceed with adding the event
            viewModel.addEvent(...)
        }
    }
}
```

---

## Step 3 — Start an Emulator or Connect a Device

### Option A: Android Emulator (recommended)
1. Open Android Studio
2. Click **Device Manager** (top-right toolbar)
3. If no emulator exists: click **Create Device**
   → Choose **Pixel 6** → **API 33 (Android 13)** → Finish
4. Press ▶ to start the emulator
5. Wait until the home screen is fully visible

### Option B: Physical Android phone
1. On your phone: **Settings → About Phone** → tap **Build Number** 7 times
2. Go to **Settings → Developer Options** → turn on **USB Debugging**
3. Connect phone to laptop via USB cable
4. Tap **Allow** on the USB debugging prompt on your phone
5. In Android Studio terminal, run `adb devices` — your phone should be listed

---

## Running the Tests

### Option A: Terminal (runs all 13 tests at once)
```bash
./gradlew connectedAndroidTest
```
Watch the emulator navigate the app live. Results print to terminal.

Full HTML report saved to:
```
app/build/reports/androidTests/connected/index.html
```

### Option B: Android Studio (easiest for demos)
1. Open the **Project** panel on the left
2. Navigate to:
   `app → src → androidTest → java → com.mysocieties.mysocieties`
3. Right-click **`LoginFragmentTest`** → **Run**
4. Or right-click the whole folder → **Run Tests in...**
   to run all 13 at once

### Option C: Run a single test
Open any test file, click the green ▶ icon next to any `@Test` function.

---

## What You Will See

The emulator/device will:
- Launch the MySocieties app automatically
- Navigate between screens
- Type text into fields
- Tap buttons
- Pass ✅ or Fail ❌ based on whether errors appear correctly

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `No devices / emulators found` | Start your emulator first, or check USB debugging |
| `AddEventFragmentTest` fails immediately | Check `TEST_EMAIL`/`TEST_PASSWORD` match Firebase |
| Tests skip to `MainActivity` unexpectedly | The `@Before signOut()` handles this automatically |
| Build fails on `navigation_add_event` ID | Check your bottom nav menu XML for the correct ID |
| Emulator is very slow | Android Studio → Help → Change Memory Settings → increase heap |
