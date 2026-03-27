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
class LoginFragmentTest {

    @Before
    fun setUp() {
        launchFragmentInContainer<LoginFragment>(themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun loginScreen_elementsVisible() {
        onView(withId(R.id.editTextEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
        onView(withId(R.id.textViewRegister)).check(matches(isDisplayed()))
    }

    @Test
    fun loginScreen_emptyFields_showsError() {
        onView(withId(R.id.buttonLogin)).perform(click())
        onView(withId(R.id.editTextEmail)).check(matches(hasErrorText("Email is required")))
    }

    @Test
    fun loginScreen_emptyPassword_showsError() {
        onView(withId(R.id.editTextEmail)).perform(typeText("test@test.com"), closeSoftKeyboard())
        onView(withId(R.id.buttonLogin)).perform(click())
        onView(withId(R.id.editTextPassword)).check(matches(hasErrorText("Password is required")))
    }

    @Test
    fun loginScreen_emailFieldAcceptsInput() {
        onView(withId(R.id.editTextEmail)).perform(typeText("test@test.com"), closeSoftKeyboard())
        onView(withId(R.id.editTextEmail)).check(matches(withText("test@test.com")))
    }

    @Test
    fun loginScreen_passwordFieldAcceptsInput() {
        onView(withId(R.id.editTextPassword)).perform(typeText("password123"), closeSoftKeyboard())
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()))
    }
}
