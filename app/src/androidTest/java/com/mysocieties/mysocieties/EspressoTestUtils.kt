package com.mysocieties.mysocieties

import android.view.View
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import org.hamcrest.Matcher

/**
 * Shared utility helpers for all Espresso tests.
 */
object EspressoTestUtils {

    /**
     * Pauses the test for [millis] milliseconds.
     *
     * Use sparingly - only needed when waiting for async operations
     * that don't have an IdlingResource set up (e.g. Firebase callbacks).
     *
     * Example usage:
     *   onView(isRoot()).perform(EspressoTestUtils.waitFor(2000))
     */
    fun waitFor(millis: Long): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> = isRoot()
            override fun getDescription(): String = "Wait for $millis milliseconds"
            override fun perform(uiController: UiController, view: View) {
                uiController.loopMainThreadForAtLeast(millis)
            }
        }
    }
}
