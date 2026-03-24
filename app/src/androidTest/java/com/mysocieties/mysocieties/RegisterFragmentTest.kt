package com.mysocieties.mysocieties

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso UI tests for RegisterFragment.
 *
 * Tests:
 *  1. registerScreen_allFieldsVisible        – checks all input fields and the register button are shown
 *  2. emptyName_showsNameError               – tapping Register with an empty name shows an error
 *  3. passwordMismatch_showsConfirmError     – mismatched passwords show an error on the confirm field
 *  4. shortPassword_showsLengthError         – a password under 6 chars shows a length error
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class RegisterFragmentTest {

    @Test
    fun registerScreen_allFieldsVisible() {
        launchFragmentInContainer<RegisterFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.nameEditText)).check(matches(isDisplayed()))
        onView(withId(R.id.emailEditText)).check(matches(isDisplayed()))
        onView(withId(R.id.passwordEditText)).check(matches(isDisplayed()))
        onView(withId(R.id.confirmPasswordEditText)).check(matches(isDisplayed()))
        onView(withId(R.id.registerButton)).check(matches(isDisplayed()))
    }

    @Test
    fun emptyName_showsNameError() {
        launchFragmentInContainer<RegisterFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.registerButton)).perform(click())

        onView(withId(R.id.nameEditText))
            .check(matches(hasErrorText("Name is required")))
    }

    @Test
    fun passwordMismatch_showsConfirmError() {
        launchFragmentInContainer<RegisterFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.nameEditText))
            .perform(typeText("Brad"), closeSoftKeyboard())
        onView(withId(R.id.emailEditText))
            .perform(typeText("brad@test.com"), closeSoftKeyboard())
        onView(withId(R.id.passwordEditText))
            .perform(typeText("password123"), closeSoftKeyboard())
        onView(withId(R.id.confirmPasswordEditText))
            .perform(typeText("differentpassword"), closeSoftKeyboard())

        onView(withId(R.id.registerButton)).perform(click())

        onView(withId(R.id.confirmPasswordEditText))
            .check(matches(hasErrorText("Passwords do not match")))
    }

    @Test
    fun shortPassword_showsLengthError() {
        launchFragmentInContainer<RegisterFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.nameEditText))
            .perform(typeText("Brad"), closeSoftKeyboard())
        onView(withId(R.id.emailEditText))
            .perform(typeText("brad@test.com"), closeSoftKeyboard())
        onView(withId(R.id.passwordEditText))
            .perform(typeText("abc"), closeSoftKeyboard())

        onView(withId(R.id.registerButton)).perform(click())

        onView(withId(R.id.passwordEditText))
            .check(matches(hasErrorText("Password must be at least 6 characters")))
    }
}
