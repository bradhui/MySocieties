package com.mysocieties.mysocieties

import android.os.Bundle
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
class SocietyPageFragmentTest {

    @Before
    fun setUp() {
        val args = Bundle().apply {
            putString("name", "Chess Club")
            putString("description", "A chess society")
            putInt("members", 10)
            putString("links", "")
            putString("societyId", "abc123")
            putBoolean("isMember", false)
        }
        launchFragmentInContainer<SocietyPageFragment>(fragmentArgs = args, themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun societyPageScreen_elementsVisible() {
        onView(withId(R.id.societyName)).check(matches(isDisplayed()))
        onView(withId(R.id.societyDescription)).check(matches(isDisplayed()))
        onView(withId(R.id.societyMembers)).check(matches(isDisplayed()))
        onView(withId(R.id.joinLeaveButton)).check(matches(isDisplayed()))
    }

    @Test
    fun societyPageScreen_correctNameDisplayed() {
        onView(withId(R.id.societyName)).check(matches(withText("Chess Club")))
    }

    @Test
    fun societyPageScreen_correctDescriptionDisplayed() {
        onView(withId(R.id.societyDescription)).check(matches(withText("A chess society")))
    }

    @Test
    fun societyPageScreen_memberCountDisplayed() {
        onView(withId(R.id.societyMembers)).check(matches(withText("10 members")))
    }

    @Test
    fun societyPageScreen_joinButton_isClickable() {
        onView(withId(R.id.joinLeaveButton)).check(matches(isClickable()))
    }

    @Test
    fun societyPageScreen_joinButton_showsJoinWhenNotMember() {
        onView(withId(R.id.joinLeaveButton)).check(matches(withText("Join")))
    }

    @Test
    fun societyPageScreen_backButton_isDisplayed() {
        onView(withId(R.id.backButton)).check(matches(isDisplayed()))
    }
}
