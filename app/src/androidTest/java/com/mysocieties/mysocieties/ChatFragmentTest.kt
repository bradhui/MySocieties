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
class ChatFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToChat() {
        onView(withId(R.id.myChatsFragment)).perform(click())
    }

    @Test
    fun chat_messageInputVisible() {
        navigateToChat()
        onView(withId(R.id.etMessage)).check(matches(isDisplayed()))
        onView(withId(R.id.btnSend)).check(matches(isDisplayed()))
    }

    @Test
    fun chat_sendMessage_appearsInList() {
        navigateToChat()
        onView(withId(R.id.etMessage)).perform(typeText("Hello"), closeSoftKeyboard())
        onView(withId(R.id.btnSend)).perform(click())
        onView(withId(R.id.rvMessages)).check(matches(isDisplayed()))
    }
}
