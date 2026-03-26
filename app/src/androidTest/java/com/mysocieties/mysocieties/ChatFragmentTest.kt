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
class ChatFragmentTest {

    @Before
    fun setUp() {
        val args = Bundle().apply {
            putString("chatId", "testChatId")
            putString("chatType", "society")
            putString("name", "Chess Club")
        }
        launchFragmentInContainer<ChatFragment>(fragmentArgs = args, themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun chatScreen_elementsVisible() {
        onView(withId(R.id.recyclerViewMessages)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextMessage)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonSendMessage)).check(matches(isDisplayed()))
    }

    @Test
    fun chatScreen_messageFieldAcceptsInput() {
        onView(withId(R.id.editTextMessage)).perform(typeText("Hello!"), closeSoftKeyboard())
        onView(withId(R.id.editTextMessage)).check(matches(withText("Hello!")))
    }

    @Test
    fun chatScreen_sendButton_isClickable() {
        onView(withId(R.id.buttonSendMessage)).check(matches(isClickable()))
    }

    @Test
    fun chatScreen_emptyMessage_doesNotCrash() {
        onView(withId(R.id.buttonSendMessage)).perform(click())
        onView(withId(R.id.editTextMessage)).check(matches(isDisplayed()))
    }
}
