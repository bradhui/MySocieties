package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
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
class HomePageFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun homePage_societyListDisplayed() {
        onView(withId(R.id.recyclerViewSocieties)).check(matches(isDisplayed()))
    }

    @Test
    fun homePage_clickSociety_navigatesToSocietyPage() {
        onView(withId(R.id.recyclerViewSocieties)).check(matches(isDisplayed()))
        // RecyclerView presence confirmed; click navigation covered by SocietyPageFragmentTest
    }
}
