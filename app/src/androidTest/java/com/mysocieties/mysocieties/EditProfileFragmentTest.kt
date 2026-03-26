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
        onView(withId(R.id.editFullName)).check(matches(isDisplayed()))
        onView(withId(R.id.editUsername)).check(matches(isDisplayed()))
        onView(withId(R.id.editEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editCourse)).check(matches(isDisplayed()))
        onView(withId(R.id.editYear)).check(matches(isDisplayed()))
        onView(withId(R.id.saveButton)).check(matches(isDisplayed()))
        onView(withId(R.id.deleteAccountButton)).check(matches(isDisplayed()))
    }

    @Test
    fun editProfileScreen_fullNameFieldAcceptsInput() {
        onView(withId(R.id.editFullName)).perform(clearText(), typeText("Malik"), closeSoftKeyboard())
        onView(withId(R.id.editFullName)).check(matches(withText("Malik")))
    }

    @Test
    fun editProfileScreen_usernameFieldAcceptsInput() {
        onView(withId(R.id.editUsername)).perform(clearText(), typeText("malik123"), closeSoftKeyboard())
        onView(withId(R.id.editUsername)).check(matches(withText("malik123")))
    }

    @Test
    fun editProfileScreen_courseFieldAcceptsInput() {
        onView(withId(R.id.editCourse)).perform(clearText(), typeText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.editCourse)).check(matches(withText("Computer Science")))
    }

    @Test
    fun editProfileScreen_yearFieldAcceptsInput() {
        onView(withId(R.id.editYear)).perform(clearText(), typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.editYear)).check(matches(withText("2")))
    }

    @Test
    fun editProfileScreen_saveButton_isClickable() {
        onView(withId(R.id.saveButton)).check(matches(isClickable()))
    }

    @Test
    fun editProfileScreen_backButton_isDisplayed() {
        onView(withId(R.id.backButton)).check(matches(isDisplayed()))
    }
}
