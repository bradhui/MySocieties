package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.google.firebase.auth.FirebaseAuth
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso UI tests for LoginFragment.
 *
 * Runs on a real Android device or emulator.
 * Firebase is signed out before each test so the app always starts on LoginFragment.
 *
 * Tests:
 *  1. emptyEmail_showsEmailRequiredError
 *  2. emptyPassword_showsPasswordRequiredError
 *  3. registerLink_navigatesToRegisterFragment
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class LoginFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    @Before
    fun signOutFirst() {
        // Sign out so we always land on LoginFragment, not skip straight to MainActivity
        FirebaseAuth.getInstance().signOut()
    }

    @Test
    fun emptyEmail_showsEmailRequiredError() {
        // Tap Sign In with nothing entered
        onView(withId(R.id.buttonLogin)).perform(click())
        // Email field should show inline error
        onView(withId(R.id.editTextEmail))
            .check(matches(hasErrorText("Email is required")))
    }

    @Test
    fun emptyPassword_showsPasswordRequiredError() {
        // Type a valid email but leave password blank
        onView(withId(R.id.editTextEmail))
            .perform(typeText("student@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.buttonLogin)).perform(click())
        // Password field should show inline error
        onView(withId(R.id.editTextPassword))
            .check(matches(hasErrorText("Password is required")))
    }

    @Test
    fun registerLink_navigatesToRegisterFragment() {
        // Tap the register link
        onView(withId(R.id.textViewRegister)).perform(click())
        // RegisterFragment heading should be visible
        onView(withText("Create Account"))
            .check(matches(isDisplayed()))
    }
}
