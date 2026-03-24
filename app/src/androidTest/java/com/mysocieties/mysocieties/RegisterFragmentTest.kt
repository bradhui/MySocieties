package com.mysocieties.mysocieties

import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

@RunWith(AndroidJUnit4::class)
@LargeTest
class RegisterFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    // ----------------------------------------------------------------
    // Helper: navigate from LoginFragment to RegisterFragment
    // ----------------------------------------------------------------
    private fun navigateToRegister() {
        onView(withId(R.id.textViewRegister)).perform(click())
    }

    // ----------------------------------------------------------------
    // Test 1: All registration fields are visible
    // ----------------------------------------------------------------
    @Test
    fun registerScreen_elementsVisible() {
        navigateToRegister()

        onView(withId(R.id.editTextName))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextEmail))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextUsername))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextCourse))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextYear))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextPassword))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextConfirmPassword))
            .check(matches(isDisplayed()))

        onView(withId(R.id.buttonRegister))
            .check(matches(isDisplayed()))
            .check(matches(withText("Create Account")))

        onView(withId(R.id.buttonBackToLogin))
            .check(matches(isDisplayed()))
    }

    // ----------------------------------------------------------------
    // Test 2: Submitting with all empty fields shows error on Name first
    // ----------------------------------------------------------------
    @Test
    fun registerScreen_emptyFields_showsError() {
        navigateToRegister()

        onView(withId(R.id.buttonRegister)).perform(click())

        // Validation fires top-to-bottom — Name is checked first
        onView(withId(R.id.editTextName))
            .check(matches(hasErrorText("Name is required")))
    }

    // ----------------------------------------------------------------
    // Test 3: Filling all fields but mismatched passwords shows error
    // ----------------------------------------------------------------
    @Test
    fun registerScreen_passwordMismatch_showsError() {
        navigateToRegister()

        onView(withId(R.id.editTextName))
            .perform(typeText("Malik Test"), closeSoftKeyboard())

        onView(withId(R.id.editTextEmail))
            .perform(typeText("malik@test.com"), closeSoftKeyboard())

        onView(withId(R.id.editTextUsername))
            .perform(typeText("maliktest"), closeSoftKeyboard())

        onView(withId(R.id.editTextCourse))
            .perform(typeText("Computer Science"), closeSoftKeyboard())

        onView(withId(R.id.editTextYear))
            .perform(typeText("2"), closeSoftKeyboard())

        onView(withId(R.id.editTextPassword))
            .perform(typeText("password123"), closeSoftKeyboard())

        onView(withId(R.id.editTextConfirmPassword))
            .perform(typeText("differentpassword"), closeSoftKeyboard())

        onView(withId(R.id.buttonRegister)).perform(click())

        onView(withId(R.id.editTextConfirmPassword))
            .check(matches(hasErrorText("Passwords do not match")))
    }

    // ----------------------------------------------------------------
    // Test 4: Tapping "Already have an account?" navigates back to Login
    // ----------------------------------------------------------------
    @Test
    fun registerScreen_navigatesToLogin() {
        navigateToRegister()

        val navController = mock(NavController::class.java)

        activityRule.scenario.onActivity { activity ->
            val fragment = activity.supportFragmentManager
                .primaryNavigationFragment
                ?.childFragmentManager
                ?.fragments
                ?.firstOrNull { it is RegisterFragment }
            fragment?.view?.let {
                Navigation.setViewNavController(it, navController)
            }
        }

        onView(withId(R.id.buttonBackToLogin)).perform(click())

        verify(navController).popBackStack()
    }
}
