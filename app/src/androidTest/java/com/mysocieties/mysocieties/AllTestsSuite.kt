package com.mysocieties.mysocieties

import org.junit.runner.RunWith
import org.junit.runners.Suite

/**
 * Test suite that registers every Espresso UI test class.
 * Right-click this file (or the androidTest directory) in Android Studio
 * and choose "Run 'All Tests'" to execute all instrumented tests at once.
 *
 * Add each new test class to the @Suite.SuiteClasses list as you create it.
 */
@RunWith(Suite::class)
@Suite.SuiteClasses(
    LoginFragmentTest::class,
            RegisterFragmentTest::class
)
class AllTestsSuite
