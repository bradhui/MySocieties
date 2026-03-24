package com.mysocieties.mysocieties

import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    LoginFragmentTest::class,
    RegisterFragmentTest::class,
    HomePageFragmentTest::class,
    MySocietiesFragmentTest::class,
    MyEventsFragmentTest::class,
    AddEventFragmentTest::class,
    ChatFragmentTest::class,
    MyProfileFragmentTest::class,
    EditProfileFragmentTest::class,
    SettingsFragmentTest::class,
    HelpFragmentTest::class
)
class AllTestsSuite
