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
class LoginFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    // ----------------------------------------------------------------
    // Test 1: All key UI elements are visible on launch
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_elementsVisible() {
        onView(withId(R.id.editTextEmail))
            .check(matches(isDisplayed()))

        onView(withId(R.id.editTextPassword))
            .check(matches(isDisplayed()))

        onView(withId(R.id.buttonLogin))
            .check(matches(isDisplayed()))
            .check(matches(withText("Sign In")))

        onView(withId(R.id.textViewRegister))
            .check(matches(isDisplayed()))

        onView(withId(R.id.textViewAppName))
            .check(matches(withText("MySocieties")))

        onView(withId(R.id.textViewSubtitle))
            .check(matches(withText("Sign in to your account")))
    }

    // ----------------------------------------------------------------
    // Test 2: Empty email field shows inline error
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_emptyEmail_showsError() {
        onView(withId(R.id.buttonLogin))
            .perform(click())

        onView(withId(R.id.editTextEmail))
            .check(matches(hasErrorText("Email is required")))
    }

    // ----------------------------------------------------------------
    // Test 3: Empty password field (with email filled) shows inline error
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_emptyPassword_showsError() {
        onView(withId(R.id.editTextEmail))
            .perform(typeText("test@example.com"), closeSoftKeyboard())

        onView(withId(R.id.buttonLogin))
            .perform(click())

        onView(withId(R.id.editTextPassword))
            .check(matches(hasErrorText("Password is required")))
    }

    // ----------------------------------------------------------------
    // Test 4: Tapping "Register here" navigates to RegisterFragment
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_tapRegisterLink_navigatesToRegister() {
        val navController = mock(NavController::class.java)

        activityRule.scenario.onActivity { activity ->
            val fragment = activity.supportFragmentManager
                .primaryNavigationFragment
                ?.childFragmentManager
                ?.fragments
                ?.firstOrNull { it is LoginFragment }
            fragment?.view?.let {
                Navigation.setViewNavController(it, navController)
            }
        }

        onView(withId(R.id.textViewRegister))
            .perform(click())

        verify(navController)
            .navigate(R.id.action_loginFragment_to_registerFragment)
    }

    // ----------------------------------------------------------------
    // Test 5: Progress bar is GONE initially
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_progressBar_hiddenOnStart() {
        onView(withId(R.id.progressBar))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    // ----------------------------------------------------------------
    // Test 6: Login button is enabled initially
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_loginButton_enabledOnStart() {
        onView(withId(R.id.buttonLogin))
            .check(matches(isEnabled()))
    }

    // ----------------------------------------------------------------
    // Test 7: User can type into email and password fields
    // ----------------------------------------------------------------
    @Test
    fun loginScreen_userCanTypeCredentials() {
        onView(withId(R.id.editTextEmail))
            .perform(typeText("student@example.com"), closeSoftKeyboard())
            .check(matches(withText("student@example.com")))

        onView(withId(R.id.editTextPassword))
            .perform(typeText("mypassword"), closeSoftKeyboard())
            .check(matches(withText("mypassword")))
    }
}
