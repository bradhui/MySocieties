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
 * Espresso UI tests for LoginFragment.
 *
 * Tests:
 *  1. loginScreen_allFieldsVisible         - checks email, password, and login button are on screen
 *  2. emptyEmail_showsEmailError           - tapping Login with no email shows an error on the email field
 *  3. emptyPassword_showsPasswordError     - entering an email but no password shows an error on the password field
 *  4. invalidEmailFormat_showsFormatError  - entering a badly formatted email shows an error
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class LoginFragmentTest {

    @Test
    fun loginScreen_allFieldsVisible() {
        launchFragmentInContainer<LoginFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.editTextEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
    }

    @Test
    fun emptyEmail_showsEmailError() {
        launchFragmentInContainer<LoginFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.buttonLogin)).perform(click())

        onView(withId(R.id.editTextEmail))
            .check(matches(hasErrorText("Email is required")))
    }

    @Test
    fun emptyPassword_showsPasswordError() {
        launchFragmentInContainer<LoginFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.editTextEmail))
            .perform(typeText("test@test.com"), closeSoftKeyboard())

        onView(withId(R.id.buttonLogin)).perform(click())

        onView(withId(R.id.editTextPassword))
            .check(matches(hasErrorText("Password is required")))
    }

    @Test
    fun invalidEmailFormat_showsFormatError() {
        launchFragmentInContainer<LoginFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.editTextEmail))
            .perform(typeText("notanemail"), closeSoftKeyboard())

        onView(withId(R.id.buttonLogin)).perform(click())

        onView(withId(R.id.editTextEmail))
            .check(matches(hasErrorText("Enter a valid email")))
    }
}
