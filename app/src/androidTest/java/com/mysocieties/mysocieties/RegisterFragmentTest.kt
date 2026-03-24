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
 * Espresso UI tests for RegisterFragment.
 *
 * Navigates from LoginFragment -> RegisterFragment before each test,
 * then verifies every inline validation error message.
 *
 * Tests:
 *  1. emptyName_showsNameRequiredError
 *  2. emptyEmail_showsEmailRequiredError
 *  3. emptyUsername_showsUsernameRequiredError
 *  4. emptyCourse_showsCourseRequiredError
 *  5. emptyYear_showsYearRequiredError
 *  6. emptyPassword_showsPasswordRequiredError
 *  7. mismatchedPasswords_showsPasswordMismatchError
 *  8. backToLogin_navigatesBackToLoginFragment
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class RegisterFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    @Before
    fun navigateToRegisterFragment() {
        // Sign out first so we start on LoginFragment
        FirebaseAuth.getInstance().signOut()
        // Navigate to RegisterFragment via the register link
        onView(withId(R.id.textViewRegister)).perform(click())
    }

    @Test
    fun emptyName_showsNameRequiredError() {
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextName))
            .check(matches(hasErrorText("Name is required")))
    }

    @Test
    fun emptyEmail_showsEmailRequiredError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextEmail))
            .check(matches(hasErrorText("Email is required")))
    }

    @Test
    fun emptyUsername_showsUsernameRequiredError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail))
            .perform(typeText("alice@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextUsername))
            .check(matches(hasErrorText("Username is required")))
    }

    @Test
    fun emptyCourse_showsCourseRequiredError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail))
            .perform(typeText("alice@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.editTextUsername))
            .perform(typeText("alice99"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextCourse))
            .check(matches(hasErrorText("Course is required")))
    }

    @Test
    fun emptyYear_showsYearRequiredError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail))
            .perform(typeText("alice@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.editTextUsername))
            .perform(typeText("alice99"), closeSoftKeyboard())
        onView(withId(R.id.editTextCourse))
            .perform(typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextYear))
            .check(matches(hasErrorText("Year is required")))
    }

    @Test
    fun emptyPassword_showsPasswordRequiredError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail))
            .perform(typeText("alice@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.editTextUsername))
            .perform(typeText("alice99"), closeSoftKeyboard())
        onView(withId(R.id.editTextCourse))
            .perform(typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.editTextYear))
            .perform(typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(scrollTo(), click())
        onView(withId(R.id.editTextPassword))
            .check(matches(hasErrorText("Password is required")))
    }

    @Test
    fun mismatchedPasswords_showsPasswordMismatchError() {
        onView(withId(R.id.editTextName))
            .perform(typeText("Alice Smith"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail))
            .perform(typeText("alice@uni.ac.uk"), closeSoftKeyboard())
        onView(withId(R.id.editTextUsername))
            .perform(typeText("alice99"), closeSoftKeyboard())
        onView(withId(R.id.editTextCourse))
            .perform(typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.editTextYear))
            .perform(typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.editTextPassword))
            .perform(scrollTo(), typeText("password123"), closeSoftKeyboard())
        onView(withId(R.id.editTextConfirmPassword))
            .perform(scrollTo(), typeText("differentpass"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(scrollTo(), click())
        onView(withId(R.id.editTextConfirmPassword))
            .check(matches(hasErrorText("Passwords do not match")))
    }

    @Test
    fun backToLogin_navigatesBackToLoginFragment() {
        onView(withId(R.id.buttonBackToLogin)).perform(scrollTo(), click())
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
    }
}
