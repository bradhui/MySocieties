package com.mysocieties.mysocieties

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class EditProfileFragmentTest {

    @Before
    fun setUp() {
        launchFragmentInContainer<EditProfileFragment>(themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun editProfileScreen_elementsVisible() {
        onView(withId(R.id.editTextName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextCourse)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextYear)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonSaveProfile)).check(matches(isDisplayed()))
    }

    @Test
    fun editProfileScreen_nameFieldAcceptsInput() {
        onView(withId(R.id.editTextName)).perform(clearText(), typeText("Malik"), closeSoftKeyboard())
        onView(withId(R.id.editTextName)).check(matches(withText("Malik")))
    }

    @Test
    fun editProfileScreen_courseFieldAcceptsInput() {
        onView(withId(R.id.editTextCourse)).perform(clearText(), typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.editTextCourse)).check(matches(withText("Computer Science")))
    }

    @Test
    fun editProfileScreen_yearFieldAcceptsInput() {
        onView(withId(R.id.editTextYear)).perform(clearText(), typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.editTextYear)).check(matches(withText("2")))
    }

    @Test
    fun editProfileScreen_saveButton_isClickable() {
        onView(withId(R.id.buttonSaveProfile)).check(matches(isClickable()))
    }

    @Test
    fun editProfileScreen_emptyName_showsError() {
        onView(withId(R.id.editTextName)).perform(clearText())
        onView(withId(R.id.buttonSaveProfile)).perform(click())
        onView(withId(R.id.editTextName)).check(matches(hasErrorText("Name is required")))
    }
}
