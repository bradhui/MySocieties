package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    @Test
    fun testLoginFragmentDisplayed() {
        // Check if login fragment is displayed
        onView(withId(R.id.editTextEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
        onView(withId(R.id.textViewRegister)).check(matches(isDisplayed()))
    }

    @Test
    fun testNavigateToRegister() {
        // Click on register text to navigate to register fragment
        onView(withId(R.id.textViewRegister)).perform(click())
        // Check if register fragment is displayed
        onView(withId(R.id.editTextEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonRegister)).check(matches(isDisplayed()))
    }

    // Note: Actual login/register tests would require mocking Firebase or using test accounts
    // For now, these are UI presence tests
}
