package com.mysocieties.mysocieties

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class MyChatsFragmentTest {

    @Before
    fun setUp() {
        launchFragmentInContainer<MyChatsFragment>(themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun myChatsScreen_recyclerViewVisible() {
        onView(withId(R.id.myChatsRecyclerView)).check(matches(isDisplayed()))
    }

    @Test
    fun myChatsScreen_fragmentLoadsWithoutCrash() {
        onView(withId(R.id.myChatsRecyclerView)).check(matches(isDisplayed()))
    }
}
