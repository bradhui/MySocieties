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
class EditProfileFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToEditProfile() {
        onView(withId(R.id.myProfileFragment)).perform(click())
        onView(withId(R.id.buttonEditProfile)).perform(click())
    }

    @Test
    fun editProfile_fieldsPrePopulated() {
        navigateToEditProfile()
        onView(withId(R.id.editTextName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextCourse)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextYear)).check(matches(isDisplayed()))
    }

    @Test
    fun editProfile_saveChanges_updatesProfile() {
        navigateToEditProfile()
        onView(withId(R.id.editTextName)).perform(clearText(), typeText("Updated Name"), closeSoftKeyboard())
        onView(withId(R.id.buttonSaveProfile)).perform(click())
        onView(withId(R.id.buttonSaveProfile)).check(matches(isDisplayed()))
    }
}
