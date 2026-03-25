package com.mysocieties.mysocieties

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

@RunWith(AndroidJUnit4::class)
@LargeTest
class RegisterFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    private fun navigateToRegister() {
        onView(withId(R.id.textViewRegister)).perform(click())
    }

    @Test
    fun registerScreen_elementsVisible() {
        navigateToRegister()
        onView(withId(R.id.editTextName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextUsername)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextCourse)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextYear)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextConfirmPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonRegister)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonBackToLogin)).check(matches(isDisplayed()))
    }

    @Test
    fun registerScreen_emptyFields_showsError() {
        navigateToRegister()
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextName)).check(matches(hasErrorText("Name is required")))
    }

    @Test
    fun registerScreen_passwordMismatch_showsError() {
        navigateToRegister()
        onView(withId(R.id.editTextName)).perform(typeText("Test User"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail)).perform(typeText("test@test.com"), closeSoftKeyboard())
        onView(withId(R.id.editTextUsername)).perform(typeText("testuser"), closeSoftKeyboard())
        onView(withId(R.id.editTextCourse)).perform(typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.editTextYear)).perform(typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.editTextPassword)).perform(typeText("password123"), closeSoftKeyboard())
        onView(withId(R.id.editTextConfirmPassword)).perform(typeText("different999"), closeSoftKeyboard())
        onView(withId(R.id.buttonRegister)).perform(click())
        onView(withId(R.id.editTextConfirmPassword)).check(matches(hasErrorText("Passwords do not match")))
    }

    @Test
    fun registerScreen_navigatesToLogin() {
        navigateToRegister()
        onView(withId(R.id.buttonBackToLogin)).perform(click())
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
    }
}
